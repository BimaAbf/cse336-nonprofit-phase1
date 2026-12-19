package nonprofit.patterns.template.classes;

import java.time.LocalDate;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.service.VolunteerService.ServiceLine;
import nonprofit.model.service.VolunteerService.ServiceRecord;
import nonprofit.patterns.template.interfaces.DocumentTemplate;

/**
 * PATTERN: Template Method | ROLE: ConcreteClass - certificate of volunteer service listing the
 * hours worked at completed events. Overrides the checkIssuable() hook: no hours, no certificate.
 */
public class VolunteerCertificateDocument extends DocumentTemplate {

    private final ServiceRecord record;

    public VolunteerCertificateDocument(ServiceRecord record) {
        this.record = record;
    }

    @Override
    protected void checkIssuable() {
        if (record.totalHours().signum() <= 0) {
            throw new DomainException(record.volunteer().getFullName()
                    + " has no hours on completed events yet, so no certificate can be issued.");
        }
    }

    @Override
    protected String kind() {
        return "Volunteer certificate";
    }

    @Override
    protected String documentNumber() {
        return String.format("VC-%d-%06d", LocalDate.now().getYear(), record.volunteer().getId());
    }

    @Override
    protected String title() {
        return "Certificate of volunteer service";
    }

    @Override
    protected void addRecipient(PrintedDocument document) {
        document.addressedTo("Awarded to", List.of(record.volunteer().getFullName()));
    }

    @Override
    protected void addBody(PrintedDocument document) {
        document.paragraph("This certifies that " + record.volunteer().getFullName() + " has given "
                + record.totalHours().stripTrailingZeros().toPlainString()
                + " hours of volunteer service to our community programmes.");
        document.table(List.of(new PrintedDocument.Column("Event", false), new PrintedDocument.Column("Date", false),
                new PrintedDocument.Column("Hours", true)), "");
        for (ServiceLine line : record.lines()) {
            document.row(line.event().getTitle(), line.event().getStartAt().toLocalDate().toString(),
                    line.hours().stripTrailingZeros().toPlainString());
        }
    }

    @Override
    protected void addTotals(PrintedDocument document) {
        document.total("Total hours", record.totalHours().stripTrailingZeros().toPlainString());
    }

    @Override
    protected String closingMessage() {
        return "With our sincere thanks for your time and dedication.";
    }
}
