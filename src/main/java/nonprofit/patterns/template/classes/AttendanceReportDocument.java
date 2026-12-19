package nonprofit.patterns.template.classes;

import java.math.BigDecimal;
import java.util.List;

import nonprofit.core.Money;
import nonprofit.model.Event;
import nonprofit.model.EventRegistration;
import nonprofit.model.service.EventService.AttendanceSheet;
import nonprofit.model.service.EventService.VolunteerLine;
import nonprofit.patterns.template.interfaces.DocumentTemplate;

/**
 * PATTERN: Template Method | ROLE: ConcreteClass - internal attendance report of one event
 * (programme monitoring). Overrides the needsSignature() hook: an internal report is not signed.
 */
public class AttendanceReportDocument extends DocumentTemplate {

    private final AttendanceSheet sheet;

    public AttendanceReportDocument(AttendanceSheet sheet) {
        this.sheet = sheet;
    }

    @Override
    protected String kind() {
        return "Attendance report";
    }

    @Override
    protected String documentNumber() {
        return String.format("AR-%06d", sheet.event().getId());
    }

    @Override
    protected String title() {
        return "Attendance report - " + sheet.event().getTitle();
    }

    @Override
    protected void addRecipient(PrintedDocument document) {
        document.addressedTo("Prepared for", List.of("Programme team (internal)"));
    }

    @Override
    protected void addBody(PrintedDocument document) {
        Event event = sheet.event();
        document.fact("Event type", sheet.eventType());
        document.fact("Date", event.startText());
        document.fact("Location", event.getLocation());
        document.fact("Status", event.state().label());
        document.fact("Capacity", event.getCapacity() + " seats");
        document.table(List.of(new PrintedDocument.Column("Attendee", false),
                new PrintedDocument.Column("Ticket", false), new PrintedDocument.Column("Attended", false)),
                "Nobody has registered.");
        for (EventRegistration r : sheet.registrations()) {
            document.row(r.getAttendeeName(), r.getTicketCode(), r.isAttended() ? "Yes" : "No");
        }
    }

    @Override
    protected void addTotals(PrintedDocument document) {
        int registered = sheet.registrations().size();
        long attended = sheet.registrations().stream().filter(EventRegistration::isAttended).count();
        BigDecimal hours = sheet.volunteers().stream().map(VolunteerLine::hours).reduce(Money.ZERO, BigDecimal::add);
        document.total("Registered", String.valueOf(registered));
        document.total("Attended", attended + (registered == 0 ? "" : " (" + attended * 100 / registered + "%)"));
        document.total("Volunteers", String.valueOf(sheet.volunteers().size()));
        document.total("Volunteer hours", hours.stripTrailingZeros().toPlainString());
    }

    @Override
    protected boolean needsSignature() {
        return false;
    }
}
