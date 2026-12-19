package nonprofit.patterns.template.classes;

import java.util.List;

import nonprofit.model.service.DonationService.StatementLine;
import nonprofit.model.service.DonationService.TaxStatement;
import nonprofit.patterns.template.interfaces.DocumentTemplate;

/**
 * PATTERN: Template Method | ROLE: ConcreteClass - one donor's annual statement for the tax
 * authority: every received gift of the year with its deductible amount.
 */
public class TaxStatementDocument extends DocumentTemplate {

    private final TaxStatement statement;

    public TaxStatementDocument(TaxStatement statement) {
        this.statement = statement;
    }

    @Override
    protected String kind() {
        return "Annual tax statement";
    }

    @Override
    protected String documentNumber() {
        return String.format("TS-%d-%06d", statement.year(), statement.donor().getId());
    }

    @Override
    protected String title() {
        return "Annual donation statement " + statement.year();
    }

    @Override
    protected void addRecipient(PrintedDocument document) {
        document.addressedTo("Donor", List.of(statement.donor().getFullName(), statement.donor().getEmail()));
    }

    @Override
    protected void addBody(PrintedDocument document) {
        document.table(List.of(new PrintedDocument.Column("Date", false), new PrintedDocument.Column("Type", false),
                new PrintedDocument.Column("Amount", true), new PrintedDocument.Column("Deductible", true)),
                "No received donations in " + statement.year() + ".");
        for (StatementLine line : statement.lines()) {
            document.row(line.donation().getDonationDate().toString(), line.typeName(),
                    money(line.donation().getAmount()), money(line.deduction().deductible()));
        }
    }

    @Override
    protected void addTotals(PrintedDocument document) {
        document.total("Total donated", money(statement.total()));
        document.total("Total deductible", money(statement.totalDeductible()));
    }

    @Override
    protected List<String> notes() {
        return List.of("Only donations with status \"Received\" are included. "
                + "Deductible amounts follow each donation type's tax rule.");
    }
}
