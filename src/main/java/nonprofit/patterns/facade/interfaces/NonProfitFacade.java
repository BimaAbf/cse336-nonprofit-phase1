package nonprofit.patterns.facade.interfaces;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import nonprofit.model.AuditEntry;
import nonprofit.model.Beneficiary;
import nonprofit.model.Distribution;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.Entity;
import nonprofit.model.Event;
import nonprofit.model.EventRegistration;
import nonprofit.model.LookupItem;
import nonprofit.model.Message;
import nonprofit.model.Role;
import nonprofit.model.User;
import nonprofit.model.Volunteer;
import nonprofit.model.VolunteerAssignment;
import nonprofit.model.repository.LookupTable;
import nonprofit.model.service.BeneficiaryService.ImpactSummary;
import nonprofit.model.service.DashboardService.Summary;
import nonprofit.model.spec.EntitySpec;
import nonprofit.patterns.command.classes.CommandInvoker.HistoryEntry;
import nonprofit.patterns.strategy.classes.Deduction;
import nonprofit.patterns.strategy.classes.VolunteerMatcher;
import nonprofit.patterns.template.classes.PrintedDocument;

/**
 * PATTERN: Facade | ROLE: Facade (interface)
 * WHY: the controllers need one simple entry point into the system. Behind it there are about a
 *      dozen subsystem classes (DonationService, EventService, VolunteerService,
 *      BeneficiaryService, CommunicationService, DocumentService, LookupService, RecordService,
 *      DashboardService, the DataStore and the CommandInvoker). Each method here is one thing a
 *      page needs ("everything to show on the event page", "register this attendee"); the
 *      implementation decides which subsystems to call and in which order.
 * Implemented by NonProfitFacadeImpl. Declared as an interface so SecuredFacadeProxy (Proxy
 * pattern) can stand in front of it with the same methods.
 */
public interface NonProfitFacade {

    // ---- Page data (several subsystems combined into one result) ----

    /** Everything the event page shows. */
    record EventOverview(Event event, String eventType, Map<Long, String> skillNames,
                         List<EventRegistration> registrations, List<VolunteerAssignment> assignments,
                         Map<Long, String> volunteerNames, List<VolunteerMatcher.Match> suggestions) {
    }

    /** Everything the volunteer page shows. */
    record VolunteerOverview(Volunteer volunteer, Map<Long, String> skillNames,
                             List<VolunteerAssignment> assignments, Map<Long, Event> events,
                             BigDecimal totalHours, boolean canIssueCertificate) {
    }

    /** Everything the donor page shows. */
    record DonorOverview(Donor donor, List<Donation> donations, Map<Long, Deduction> deductions) {
    }

    /** Names used in donation tables: donors, donation types and payment methods by id. */
    record DonationNames(Map<Long, String> donors, Map<Long, String> types, Map<Long, String> methods) {
    }

    /** Everything the beneficiary page shows. */
    record BeneficiaryOverview(Beneficiary beneficiary, String needCategory, List<Distribution> distributions) {
    }

    /** Everything the communication page shows. */
    record CommunicationOverview(Map<String, String> audiences, List<Message> recentMessages, List<String> outboxTail) {
    }

    /** What the System admin page shows. */
    record SystemOverview(Map<String, Integer> tableSizes, Map<String, Integer> liveCounters,
                          Map<String, String> paymentGateways, String currentGateway) {
    }

    /** How many messages went out and how many were tried. */
    record Delivery(long sent, long attempted) {
    }

    // ---- Dashboard ----

    Summary dashboard();

    // ---- Records (generic CRUD of donors, volunteers, events, beneficiaries) ----

    List<Entity> listRecords(EntitySpec spec);

    Entity getRecord(EntitySpec spec, long id);

    void createRecord(EntitySpec spec, Entity record);

    void updateRecord(EntitySpec spec, Entity record);

    void deleteRecord(EntitySpec spec, long id);

    // ---- Look-up tables ----

    /** All rows, active or not. */
    List<LookupItem> lookupItems(LookupTable table);

    /** Active rows only, for forms. */
    List<LookupItem> lookupOptions(LookupTable table);

    LookupItem lookupItem(LookupTable table, long id);

    void saveLookupItem(LookupTable table, LookupItem item);

    void deleteLookupItem(LookupTable table, long id);

    // ---- Donations ----

    List<Donation> donations();

    DonationNames donationNames();

    List<Donor> donorsByName();

    String paymentGatewayName();

    Donation recordDonation(Donation donation);

    /** Returns the donor's id. Undoable (Command). */
    long markDonationReceived(long donationId);

    /** Returns the donor's id. Undoable (Command). */
    long deleteDonation(long donationId);

    DonorOverview donorOverview(long donorId);

    PrintedDocument donationReceipt(long donationId);

    PrintedDocument taxStatement(long donorId, int year);

    // ---- Events ----

    EventOverview eventOverview(long eventId, String matchingStrategy);

    Event changeEventState(long eventId, String action);

    void registerAttendee(long eventId, String name, String email, String phone);

    /** Returns the event's id. */
    long setAttendance(long registrationId, boolean attended);

    /** Marks every registered attendee present as one undoable action; returns how many. */
    int checkInEveryone(long eventId);

    void assignVolunteer(long eventId, long volunteerId, String matchingStrategy);

    /** Returns the event's id. */
    long logHours(long assignmentId, String hours);

    PrintedDocument attendanceReport(long eventId);

    // ---- Volunteers ----

    VolunteerOverview volunteerOverview(long volunteerId);

    PrintedDocument volunteerCertificate(long volunteerId);

    // ---- Beneficiaries ----

    BeneficiaryOverview beneficiaryOverview(long beneficiaryId);

    void recordDistribution(long beneficiaryId, String item, String quantity, String unitValue);

    List<ImpactSummary> impactByNeed();

    // ---- Communication ----

    CommunicationOverview communicationOverview();

    /** Send a message to a whole audience (keys from communicationOverview().audiences()). */
    Delivery sendAnnouncement(String audience, String subject, String body, boolean urgent);

    // ---- User accounts ----

    List<User> users();

    User createUser(String username, String displayName, Role role, String password);

    void changeUserRole(long userId, Role role);

    void setUserActive(long userId, boolean active);

    void resetUserPassword(long userId, String password);

    // ---- Administration ----

    /** Newest first, at most 300 lines. */
    List<AuditEntry> auditLog();

    SystemOverview systemOverview();

    /** Switch the payment gateway (Adapter) used for card gifts, until the next restart. */
    void choosePaymentGateway(String code);

    // ---- Action history (Command) ----

    List<HistoryEntry> actionHistory();

    Optional<String> nextUndo();

    String undoLastAction();
}
