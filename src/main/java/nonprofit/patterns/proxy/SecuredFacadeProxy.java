package nonprofit.patterns.proxy;

import java.util.List;
import java.util.Optional;

import nonprofit.core.AccessDeniedException;
import nonprofit.patterns.facade.NonProfitFacade;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.Entity;
import nonprofit.model.Event;
import nonprofit.model.LookupItem;
import nonprofit.model.Permission;
import nonprofit.model.Role;
import nonprofit.model.User;
import nonprofit.model.repository.LookupTable;
import nonprofit.model.service.BeneficiaryService.ImpactSummary;
import nonprofit.model.service.DashboardService.Summary;
import nonprofit.model.spec.EntitySpec;
import nonprofit.patterns.command.CommandInvoker.HistoryEntry;
import nonprofit.patterns.template.PrintedDocument;

/**
 * PATTERN: Proxy (protection proxy) | ROLE: Proxy
 * Subject: NonProfitFacade. RealSubject: NonProfitFacadeImpl.
 * WHY: the controllers must not decide who may do what, and the real facade should not be mixed
 *      with security checks. One proxy is made for each request, for the signed-in user. It has
 *      the same methods as the real facade; each one first checks the user's role and only then
 *      passes the call on. A refused call throws AccessDeniedException (HTTP 403 / error message)
 *      and never reaches the real object.
 *        Viewer - read only, without beneficiaries' personal data or the message log;
 *        Staff  - day-to-day work (record, register, assign, check in, send, undo);
 *        Admin  - also deletes, look-up tables and user accounts.
 */
public class SecuredFacadeProxy implements NonProfitFacade {

    private final NonProfitFacade real;
    private final User user;

    public SecuredFacadeProxy(NonProfitFacade real, User user) {
        this.real = real;
        this.user = user;
    }

    /** The signed-in user this proxy checks against. */
    public User user() {
        return user;
    }

    private void require(Permission permission, String what) {
        if (user == null) {
            throw new AccessDeniedException("Please sign in first.");
        }
        if (!user.can(permission)) {
            throw new AccessDeniedException("Access denied: a " + user.getRole().label()
                    + " account cannot " + what + ".");
        }
    }

    /** Beneficiaries hold personal data, so reading them needs VIEW_PRIVATE. */
    private void requireForRecords(EntitySpec spec, String what) {
        require("beneficiaries".equals(spec.key()) ? Permission.VIEW_PRIVATE : Permission.VIEW,
                "beneficiaries".equals(spec.key()) ? "see beneficiaries' personal data" : what);
    }

    @Override
    public Summary dashboard() {
        require(Permission.VIEW, "see the dashboard");
        return real.dashboard();
    }

    @Override
    public List<Entity> listRecords(EntitySpec spec, String search) {
        requireForRecords(spec, "see records");
        return real.listRecords(spec, search);
    }

    @Override
    public Entity getRecord(EntitySpec spec, long id) {
        requireForRecords(spec, "see records");
        return real.getRecord(spec, id);
    }

    @Override
    public void createRecord(EntitySpec spec, Entity record) {
        require(Permission.OPERATE, "add records");
        real.createRecord(spec, record);
    }

    @Override
    public void updateRecord(EntitySpec spec, Entity record) {
        require(Permission.OPERATE, "edit records");
        real.updateRecord(spec, record);
    }

    @Override
    public void deleteRecord(EntitySpec spec, long id) {
        require(Permission.DELETE, "delete records");
        real.deleteRecord(spec, id);
    }

    @Override
    public List<LookupItem> lookupItems(LookupTable table) {
        require(Permission.VIEW, "see look-up tables");
        return real.lookupItems(table);
    }

    @Override
    public List<LookupItem> lookupOptions(LookupTable table) {
        require(Permission.VIEW, "see look-up tables");
        return real.lookupOptions(table);
    }

    @Override
    public LookupItem lookupItem(LookupTable table, long id) {
        require(Permission.VIEW, "see look-up tables");
        return real.lookupItem(table, id);
    }

    @Override
    public void saveLookupItem(LookupTable table, LookupItem item) {
        require(Permission.ADMINISTER, "change look-up tables");
        real.saveLookupItem(table, item);
    }

    @Override
    public void deleteLookupItem(LookupTable table, long id) {
        require(Permission.ADMINISTER, "change look-up tables");
        real.deleteLookupItem(table, id);
    }

    @Override
    public List<Donation> donations(String search, String status) {
        require(Permission.VIEW, "see donations");
        return real.donations(search, status);
    }

    @Override
    public DonationNames donationNames() {
        require(Permission.VIEW, "see donations");
        return real.donationNames();
    }

    @Override
    public List<Donor> donorsByName() {
        require(Permission.VIEW, "see donors");
        return real.donorsByName();
    }

    @Override
    public String paymentGatewayName() {
        require(Permission.VIEW, "see donations");
        return real.paymentGatewayName();
    }

    @Override
    public Donation recordDonation(Donation donation) {
        require(Permission.OPERATE, "record donations");
        return real.recordDonation(donation);
    }

    @Override
    public long markDonationReceived(long donationId) {
        require(Permission.OPERATE, "mark donations as received");
        return real.markDonationReceived(donationId);
    }

    @Override
    public long deleteDonation(long donationId) {
        require(Permission.DELETE, "delete donations");
        return real.deleteDonation(donationId);
    }

    @Override
    public DonorOverview donorOverview(long donorId) {
        require(Permission.VIEW, "see donors");
        return real.donorOverview(donorId);
    }

    @Override
    public PrintedDocument donationReceipt(long donationId) {
        require(Permission.VIEW, "print receipts");
        return real.donationReceipt(donationId);
    }

    @Override
    public PrintedDocument taxStatement(long donorId, int year) {
        require(Permission.VIEW, "print tax statements");
        return real.taxStatement(donorId, year);
    }

    @Override
    public EventOverview eventOverview(long eventId, String matchingStrategy) {
        require(Permission.VIEW, "see events");
        return real.eventOverview(eventId, matchingStrategy);
    }

    @Override
    public Event changeEventState(long eventId, String action) {
        require(Permission.OPERATE, "change an event's status");
        return real.changeEventState(eventId, action);
    }

    @Override
    public void registerAttendee(long eventId, String name, String email, String phone) {
        require(Permission.OPERATE, "register attendees");
        real.registerAttendee(eventId, name, email, phone);
    }

    @Override
    public long setAttendance(long registrationId, boolean attended) {
        require(Permission.OPERATE, "check attendees in");
        return real.setAttendance(registrationId, attended);
    }

    @Override
    public int checkInEveryone(long eventId) {
        require(Permission.OPERATE, "check attendees in");
        return real.checkInEveryone(eventId);
    }

    @Override
    public Delivery sendEventReminder(long eventId) {
        require(Permission.OPERATE, "send reminders");
        return real.sendEventReminder(eventId);
    }

    @Override
    public void assignVolunteer(long eventId, long volunteerId, String matchingStrategy) {
        require(Permission.OPERATE, "assign volunteers");
        real.assignVolunteer(eventId, volunteerId, matchingStrategy);
    }

    @Override
    public long logHours(long assignmentId, String hours) {
        require(Permission.OPERATE, "log volunteer hours");
        return real.logHours(assignmentId, hours);
    }

    @Override
    public PrintedDocument attendanceReport(long eventId) {
        require(Permission.VIEW, "print attendance reports");
        return real.attendanceReport(eventId);
    }

    @Override
    public VolunteerOverview volunteerOverview(long volunteerId) {
        require(Permission.VIEW, "see volunteers");
        return real.volunteerOverview(volunteerId);
    }

    @Override
    public PrintedDocument volunteerCertificate(long volunteerId) {
        require(Permission.VIEW, "print certificates");
        return real.volunteerCertificate(volunteerId);
    }

    @Override
    public BeneficiaryOverview beneficiaryOverview(long beneficiaryId) {
        require(Permission.VIEW_PRIVATE, "see beneficiaries' personal data");
        return real.beneficiaryOverview(beneficiaryId);
    }

    @Override
    public void recordDistribution(long beneficiaryId, String item, String quantity, String unitValue) {
        require(Permission.OPERATE, "record aid distributions");
        real.recordDistribution(beneficiaryId, item, quantity, unitValue);
    }

    @Override
    public List<ImpactSummary> impactByNeed() {
        require(Permission.VIEW, "see the impact summary");
        return real.impactByNeed();
    }

    @Override
    public CommunicationOverview communicationOverview() {
        require(Permission.VIEW_PRIVATE, "see the message log");
        return real.communicationOverview();
    }

    @Override
    public Delivery sendAnnouncement(String audience, String subject, String body, boolean urgent) {
        require(Permission.OPERATE, "send messages");
        return real.sendAnnouncement(audience, subject, body, urgent);
    }

    @Override
    public int postOnSocialMedia(List<String> platforms, String text) {
        require(Permission.OPERATE, "post on social media");
        return real.postOnSocialMedia(platforms, text);
    }

    @Override
    public List<User> users() {
        require(Permission.ADMINISTER, "manage user accounts");
        return real.users();
    }

    @Override
    public User createUser(String username, String displayName, Role role, String password) {
        require(Permission.ADMINISTER, "manage user accounts");
        return real.createUser(username, displayName, role, password);
    }

    @Override
    public void changeUserRole(long userId, Role role) {
        require(Permission.ADMINISTER, "manage user accounts");
        real.changeUserRole(userId, role);
    }

    @Override
    public void setUserActive(long userId, boolean active) {
        require(Permission.ADMINISTER, "manage user accounts");
        real.setUserActive(userId, active);
    }

    @Override
    public void resetUserPassword(long userId, String password) {
        require(Permission.ADMINISTER, "manage user accounts");
        real.resetUserPassword(userId, password);
    }

    @Override
    public AuditPage auditLog(String action, String search) {
        require(Permission.ADMINISTER, "see the audit log");
        return real.auditLog(action, search);
    }

    @Override
    public SystemOverview systemOverview() {
        require(Permission.ADMINISTER, "see the system settings");
        return real.systemOverview();
    }

    @Override
    public void choosePaymentGateway(String code) {
        require(Permission.ADMINISTER, "change the payment gateway");
        real.choosePaymentGateway(code);
    }

    @Override
    public List<HistoryEntry> actionHistory() {
        require(Permission.VIEW, "see the action history");
        return real.actionHistory();
    }

    @Override
    public Optional<String> nextUndo() {
        require(Permission.VIEW, "see the action history");
        return real.nextUndo();
    }

    @Override
    public String undoLastAction() {
        require(Permission.OPERATE, "undo actions");
        return real.undoLastAction();
    }
}
