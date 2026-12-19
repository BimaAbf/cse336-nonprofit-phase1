package nonprofit.model.service;

import nonprofit.patterns.template.classes.AttendanceReportDocument;
import nonprofit.patterns.template.classes.DonationReceiptDocument;
import nonprofit.patterns.template.classes.PrintedDocument;
import nonprofit.patterns.template.classes.TaxStatementDocument;
import nonprofit.patterns.template.classes.VolunteerCertificateDocument;
import nonprofit.patterns.template.interfaces.DocumentTemplate;

/**
 * Printable documents (receipts, tax statements, volunteer certificates, attendance reports).
 * Each method gathers the data and hands it to the matching DocumentTemplate subclass; the
 * template method generate() then builds the document in the same order for every kind.
 */
public class DocumentService {

    private final DonationService donations;
    private final VolunteerService volunteers;
    private final EventService events;

    public DocumentService(DonationService donations, VolunteerService volunteers, EventService events) {
        this.donations = donations;
        this.volunteers = volunteers;
        this.events = events;
    }

    public PrintedDocument receipt(long donationId) {
        return generate(new DonationReceiptDocument(donations.receipt(donationId)));
    }

    public PrintedDocument taxStatement(long donorId, int year) {
        return generate(new TaxStatementDocument(donations.taxStatement(donorId, year)));
    }

    public PrintedDocument volunteerCertificate(long volunteerId) {
        return generate(new VolunteerCertificateDocument(volunteers.serviceRecord(volunteerId)));
    }

    public PrintedDocument attendanceReport(long eventId) {
        return generate(new AttendanceReportDocument(events.attendanceSheet(eventId)));
    }

    /** A certificate can be issued once the volunteer has hours on a completed event. */
    public boolean canIssueCertificate(long volunteerId) {
        return volunteers.serviceRecord(volunteerId).totalHours().signum() > 0;
    }

    private static PrintedDocument generate(DocumentTemplate template) {
        return template.generate();
    }
}
