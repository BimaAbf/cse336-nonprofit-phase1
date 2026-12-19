package nonprofit.patterns.facade;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import nonprofit.core.ValidationException;
import nonprofit.model.AuditEntry;
import nonprofit.model.Beneficiary;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.Editable;
import nonprofit.model.Entity;
import nonprofit.model.Event;
import nonprofit.model.LookupItem;
import nonprofit.model.Message;
import nonprofit.model.Recipient;
import nonprofit.model.Role;
import nonprofit.model.User;
import nonprofit.model.Volunteer;
import nonprofit.model.repository.DataStore;
import nonprofit.model.repository.LookupTable;
import nonprofit.model.service.BeneficiaryService;
import nonprofit.model.service.BeneficiaryService.ImpactSummary;
import nonprofit.model.service.CommunicationService;
import nonprofit.model.service.DashboardService;
import nonprofit.model.service.DashboardService.Summary;
import nonprofit.model.service.DocumentService;
import nonprofit.model.service.DonationService;
import nonprofit.model.service.EventService;
import nonprofit.model.service.LookupService;
import nonprofit.model.service.Outbox;
import nonprofit.model.service.RecordService;
import nonprofit.model.service.UserService;
import nonprofit.model.service.VolunteerService;
import nonprofit.model.spec.EntitySpec;
import nonprofit.patterns.command.AssignVolunteerCommand;
import nonprofit.patterns.command.ChangeEventStateCommand;
import nonprofit.patterns.command.Command;
import nonprofit.patterns.command.CommandInvoker;
import nonprofit.patterns.command.CommandInvoker.HistoryEntry;
import nonprofit.patterns.command.DeleteDonationCommand;
import nonprofit.patterns.command.LogHoursCommand;
import nonprofit.patterns.command.MacroCommand;
import nonprofit.patterns.command.MarkDonationReceivedCommand;
import nonprofit.patterns.command.RecordDistributionCommand;
import nonprofit.patterns.command.RegisterAttendeeCommand;
import nonprofit.patterns.command.SendEventReminderCommand;
import nonprofit.patterns.command.SetAttendanceCommand;
import nonprofit.patterns.observer.DashboardCounters;
import nonprofit.patterns.observer.EventBus;
import nonprofit.patterns.singleton.Configuration;
import nonprofit.patterns.strategy.Deduction;
import nonprofit.patterns.template.PrintedDocument;

/**
 * PATTERN: Facade | ROLE: Facade (implementation). Subsystem classes: the services, the
 * DataStore, the Outbox and the CommandInvoker. The controllers (clients) only see the
 * NonProfitFacade interface and never touch a subsystem class directly.
 * PATTERN: Command | ROLE: Client - the actions that change data are created here as Command
 * objects and handed to the CommandInvoker, so they are listed in the history and can be undone.
 */
public class NonProfitFacadeImpl implements NonProfitFacade {

    private static final Map<String, String> AUDIENCES = new LinkedHashMap<>();

    static {
        AUDIENCES.put("donors", "All donors");
        AUDIENCES.put("volunteers", "Active volunteers");
        AUDIENCES.put("beneficiaries", "All beneficiaries");
    }

    /** The subsystem classes, passed in by App (the composition root). */
    public record Subsystems(DataStore store, Outbox outbox, DonationService donations, EventService events,
                             VolunteerService volunteers, BeneficiaryService beneficiaries,
                             CommunicationService communication, DocumentService documents,
                             LookupService lookups, RecordService records, DashboardService dashboard,
                             UserService users, CommandInvoker commands, EventBus bus,
                             DashboardCounters counters) {
    }

    private final DataStore store;
    private final Outbox outbox;
    private final DonationService donations;
    private final EventService events;
    private final VolunteerService volunteers;
    private final BeneficiaryService beneficiaries;
    private final CommunicationService communication;
    private final DocumentService documents;
    private final LookupService lookups;
    private final RecordService records;
    private final DashboardService dashboard;
    private final UserService users;
    private final CommandInvoker commands;
    private final EventBus bus;
    private final DashboardCounters counters;

    public NonProfitFacadeImpl(Subsystems s) {
        this.store = s.store();
        this.outbox = s.outbox();
        this.donations = s.donations();
        this.events = s.events();
        this.volunteers = s.volunteers();
        this.beneficiaries = s.beneficiaries();
        this.communication = s.communication();
        this.documents = s.documents();
        this.lookups = s.lookups();
        this.records = s.records();
        this.dashboard = s.dashboard();
        this.users = s.users();
        this.commands = s.commands();
        this.bus = s.bus();
        this.counters = s.counters();
    }

    // ---- Dashboard ----

    @Override
    public Summary dashboard() {
        return dashboard.summary();
    }

    // ---- Records ----

    @Override
    public List<Entity> listRecords(EntitySpec spec, String search) {
        String needle = normalise(search);
        if (needle.isEmpty()) {
            return records.list(spec);
        }
        return records.list(spec).stream().filter(record -> {
            Editable editable = (Editable) record;
            StringBuilder text = new StringBuilder(editable.label());
            spec.fields().stream().filter(f -> f.lookup() == null)
                    .forEach(f -> text.append(' ').append(editable.get(f.name())));
            return normalise(text.toString()).contains(needle);
        }).toList();
    }

    private static String normalise(String text) {
        return text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public Entity getRecord(EntitySpec spec, long id) {
        return records.get(spec, id);
    }

    @Override
    public void createRecord(EntitySpec spec, Entity record) {
        records.create(spec, record);
    }

    @Override
    public void updateRecord(EntitySpec spec, Entity record) {
        records.update(spec, record);
    }

    @Override
    public void deleteRecord(EntitySpec spec, long id) {
        records.delete(spec, id);
    }

    // ---- Look-up tables ----

    @Override
    public List<LookupItem> lookupItems(LookupTable table) {
        return lookups.items(table);
    }

    @Override
    public List<LookupItem> lookupOptions(LookupTable table) {
        return lookups.options(table);
    }

    @Override
    public LookupItem lookupItem(LookupTable table, long id) {
        return lookups.get(table, id);
    }

    @Override
    public void saveLookupItem(LookupTable table, LookupItem item) {
        lookups.save(table, item);
    }

    @Override
    public void deleteLookupItem(LookupTable table, long id) {
        lookups.delete(table, id);
    }

    // ---- Donations ----

    @Override
    public List<Donation> donations(String search, String status) {
        String needle = normalise(search);
        Map<Long, String> donorNames = donationNames().donors();
        return donations.list().stream()
                .filter(d -> status == null || status.isBlank() || d.getStatus().equalsIgnoreCase(status))
                .filter(d -> needle.isEmpty() || normalise(donorNames.get(d.getDonorId()) + " " + d.getReference()
                        + " " + d.getNotes() + " " + d.getInKindDescription()).contains(needle))
                .toList();
    }

    @Override
    public DonationNames donationNames() {
        return new DonationNames(
                store.donors().all().stream().collect(Collectors.toMap(Donor::getId, Donor::getFullName)),
                store.lookupNames(LookupTable.DONATION_TYPES), store.lookupNames(LookupTable.PAYMENT_METHODS));
    }

    @Override
    public List<Donor> donorsByName() {
        return store.donors().all(Comparator.comparing(Donor::getFullName));
    }

    @Override
    public String paymentGatewayName() {
        return donations.paymentGatewayName();
    }

    @Override
    public Donation recordDonation(Donation donation) {
        return donations.record(donation);
    }

    @Override
    public long markDonationReceived(long donationId) {
        return commands.run(new MarkDonationReceivedCommand(donations, donationId)).donorId();
    }

    @Override
    public long deleteDonation(long donationId) {
        return commands.run(new DeleteDonationCommand(donations, donationId)).donorId();
    }

    @Override
    public DonorOverview donorOverview(long donorId) {
        Donor donor = store.donors().get(donorId);
        List<Donation> gifts = donations.forDonor(donorId);
        Map<Long, Deduction> deductions = new HashMap<>();
        gifts.forEach(d -> deductions.put(d.getId(), donations.deductionFor(d)));
        return new DonorOverview(donor, gifts, deductions);
    }

    @Override
    public PrintedDocument donationReceipt(long donationId) {
        return documents.receipt(donationId);
    }

    @Override
    public PrintedDocument taxStatement(long donorId, int year) {
        return documents.taxStatement(donorId, year);
    }

    // ---- Events ----

    @Override
    public EventOverview eventOverview(long eventId, String matchingStrategy) {
        Event event = events.get(eventId);
        return new EventOverview(event,
                store.lookup(LookupTable.EVENT_TYPES).get(event.getEventTypeId()).getName(),
                store.lookupNames(LookupTable.SKILLS), events.registrations(eventId),
                volunteers.assignmentsForEvent(eventId),
                store.volunteers().all().stream().collect(Collectors.toMap(Volunteer::getId, Volunteer::getFullName)),
                volunteers.suggest(eventId, matchingStrategy));
    }

    @Override
    public Event changeEventState(long eventId, String action) {
        return commands.run(new ChangeEventStateCommand(events, eventId, action)).event();
    }

    @Override
    public void registerAttendee(long eventId, String name, String email, String phone) {
        commands.run(new RegisterAttendeeCommand(events, eventId, name, email, phone));
    }

    @Override
    public long setAttendance(long registrationId, boolean attended) {
        return commands.run(new SetAttendanceCommand(events, registrationId, attended)).eventId();
    }

    @Override
    public int checkInEveryone(long eventId) {
        List<Command> steps = events.registrations(eventId).stream().filter(r -> !r.isAttended())
                .map(r -> (Command) new SetAttendanceCommand(events, r.getId(), true)).toList();
        if (!steps.isEmpty()) {
            commands.run(new MacroCommand("Marked everyone present at event #" + eventId, steps));
        }
        return steps.size();
    }

    @Override
    public Delivery sendEventReminder(long eventId) {
        SendEventReminderCommand reminder = commands.run(new SendEventReminderCommand(communication, eventId));
        return new Delivery(reminder.sent(), reminder.attempts());
    }

    @Override
    public void assignVolunteer(long eventId, long volunteerId, String matchingStrategy) {
        commands.run(new AssignVolunteerCommand(volunteers, eventId, volunteerId, matchingStrategy));
    }

    @Override
    public long logHours(long assignmentId, String hours) {
        return commands.run(new LogHoursCommand(volunteers, assignmentId, hours)).eventId();
    }

    @Override
    public PrintedDocument attendanceReport(long eventId) {
        return documents.attendanceReport(eventId);
    }

    // ---- Volunteers ----

    @Override
    public VolunteerOverview volunteerOverview(long volunteerId) {
        return new VolunteerOverview(store.volunteers().get(volunteerId), store.lookupNames(LookupTable.SKILLS),
                volunteers.assignmentsForVolunteer(volunteerId),
                store.events().all().stream().collect(Collectors.toMap(Event::getId, Function.identity())),
                volunteers.totalHours(volunteerId), documents.canIssueCertificate(volunteerId));
    }

    @Override
    public PrintedDocument volunteerCertificate(long volunteerId) {
        return documents.volunteerCertificate(volunteerId);
    }

    // ---- Beneficiaries ----

    @Override
    public BeneficiaryOverview beneficiaryOverview(long beneficiaryId) {
        Beneficiary beneficiary = store.beneficiaries().get(beneficiaryId);
        String need = store.lookupNames(LookupTable.NEED_CATEGORIES).getOrDefault(beneficiary.getNeedCategoryId(), "");
        return new BeneficiaryOverview(beneficiary, need, beneficiaries.distributionsFor(beneficiaryId));
    }

    @Override
    public void recordDistribution(long beneficiaryId, String item, String quantity, String unitValue) {
        commands.run(new RecordDistributionCommand(beneficiaries, beneficiaryId, item, quantity, unitValue));
    }

    @Override
    public List<ImpactSummary> impactByNeed() {
        return beneficiaries.impactByNeed();
    }

    // ---- Communication ----

    @Override
    public CommunicationOverview communicationOverview() {
        List<Message> recent = store.messages().all(Comparator.comparing(Message::getId).reversed())
                .stream().limit(40).toList();
        List<LookupItem> social = lookups.options(LookupTable.COMMUNICATION_CHANNELS).stream()
                .filter(c -> "social".equals(c.getExtra())).toList();
        return new CommunicationOverview(AUDIENCES, social, recent, outbox.tail(8));
    }

    @Override
    public Delivery sendAnnouncement(String audience, String subject, String body, boolean urgent) {
        if (!AUDIENCES.containsKey(audience) || subject.isBlank() || body.isBlank()) {
            throw new ValidationException(List.of("Choose an audience and write a subject and a message."));
        }
        List<Recipient> recipients = switch (audience) {
            case "donors" -> store.donors().all().stream().map(Recipient::of).toList();
            case "volunteers" -> store.volunteers().where(Volunteer::isActive).stream().map(Recipient::of).toList();
            default -> store.beneficiaries().all().stream().map(Recipient::of).toList();
        };
        long sent = 0;
        long attempted = 0;
        for (Recipient recipient : recipients) {
            for (Message message : communication.send(recipient, "announcement", subject, body, urgent, Map.of())) {
                attempted++;
                sent += message.isSent() ? 1 : 0;
            }
        }
        return new Delivery(sent, attempted);
    }

    @Override
    public int postOnSocialMedia(List<String> platforms, String text) {
        if (text.isBlank() || platforms.isEmpty()) {
            throw new ValidationException(List.of("Write the post and choose at least one platform."));
        }
        return communication.postSocial(platforms, text).size();
    }

    // ---- User accounts ----

    @Override
    public List<User> users() {
        return users.list();
    }

    @Override
    public User createUser(String username, String displayName, Role role, String password) {
        return users.create(username, displayName, role, password);
    }

    @Override
    public void changeUserRole(long userId, Role role) {
        users.changeRole(userId, role);
    }

    @Override
    public void setUserActive(long userId, boolean active) {
        users.setActive(userId, active);
    }

    @Override
    public void resetUserPassword(long userId, String password) {
        users.resetPassword(userId, password);
    }

    // ---- Administration ----

    @Override
    public AuditPage auditLog(String action, String search) {
        String needle = normalise(search);
        List<AuditEntry> all = store.audit().all(Comparator.comparing(AuditEntry::getId).reversed());
        List<String> actions = all.stream().map(AuditEntry::getAction).distinct().sorted().toList();
        List<AuditEntry> matching = all.stream()
                .filter(e -> action == null || action.isBlank() || e.getAction().equals(action))
                .filter(e -> needle.isEmpty() || normalise(e.getDetails()).contains(needle))
                .toList();
        return new AuditPage(matching.stream().limit(300).toList(), matching.size(), actions);
    }

    @Override
    public SystemOverview systemOverview() {
        Configuration config = Configuration.getInstance();
        Map<String, String> settings = new LinkedHashMap<>();
        config.withPrefix("").forEach((key, value) -> {
            if (!key.startsWith("factory.")) {
                settings.put(key, key.matches(".*(token|key|secret|password).*") ? "(set, hidden)" : value);
            }
        });
        long bytes;
        try {
            bytes = Files.exists(store.file()) ? Files.size(store.file()) : 0;
        } catch (IOException e) {
            bytes = -1;
        }
        return new SystemOverview(settings, store.file().toAbsolutePath().toString(), bytes, store.tableSizes(),
                config.withPrefix("factory.donation."), config.withPrefix("factory.channel."),
                donations.paymentGateways(), config.get("payment.gateway", "nilepay"), counters.counts(),
                bus.failures(), System.getProperty("java.version"));
    }

    @Override
    public void choosePaymentGateway(String code) {
        donations.choosePaymentGateway(code);
    }

    // ---- Action history ----

    @Override
    public List<HistoryEntry> actionHistory() {
        return commands.history();
    }

    @Override
    public Optional<String> nextUndo() {
        return commands.nextUndo();
    }

    @Override
    public String undoLastAction() {
        return commands.undoLast();
    }
}
