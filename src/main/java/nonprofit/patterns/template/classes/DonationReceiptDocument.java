package nonprofit.patterns.template.classes;

import java.util.List;

import nonprofit.model.Donation;
import nonprofit.model.service.DonationService.Receipt;
import nonprofit.patterns.template.interfaces.DocumentTemplate;

/**
 * PATTERN: Template Method | ROLE: ConcreteClass - the receipt for one received gift. The
 * deductible amount comes from the tax Strategy chosen by the donation type.
 */
public class DonationReceiptDocument extends DocumentTemplate {

    private final Receipt receipt;

    public DonationReceiptDocument(Receipt receipt) {
        this.receipt = receipt;
    }

    @Override
    protected String kind() {
        return "Donation receipt";
    }

    @Override
    protected String documentNumber() {
        return receipt.donation().getReceiptNo();
    }

    @Override
    protected String title() {
        return "Donation receipt " + documentNumber();
    }

    @Override
    protected void addRecipient(PrintedDocument document) {
        document.addressedTo("Received from", List.of(receipt.donor().getFullName(),
                receipt.donor().getEmail(), receipt.donor().getPhone()));
    }

    @Override
    protected void addBody(PrintedDocument document) {
        Donation d = receipt.donation();
        document.fact("Date received", d.getDonationDate().toString());
        document.fact("Donation type", receipt.donationType().getName());
        document.fact("Payment method", receipt.paymentMethod().getName()
                + (d.getReference().isBlank() ? "" : " (ref. " + d.getReference() + ")"));
        if (!d.getInKindDescription().isBlank()) {
            document.fact("Goods", d.getInKindDescription());
        }
        document.fact("Amount", money(d.getAmount()));
    }

    @Override
    protected void addTotals(PrintedDocument document) {
        document.total("Tax-deductible amount", money(receipt.deduction().deductible()));
    }

    @Override
    protected List<String> notes() {
        return List.of(receipt.deduction().explanation());
    }

    @Override
    protected String closingMessage() {
        return "Thank you for supporting our community programmes.";
    }
}
