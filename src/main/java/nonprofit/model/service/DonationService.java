package nonprofit.model.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import nonprofit.core.DomainException;
import nonprofit.core.Money;
import nonprofit.core.ValidationException;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.LookupItem;
import nonprofit.model.repository.DataStore;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.factory.donation.DonationMethod;
import nonprofit.patterns.factory.donation.DonationMethodFactory;
import nonprofit.patterns.observer.EventBus;
import nonprofit.patterns.observer.Events;
import nonprofit.patterns.singleton.Configuration;
import nonprofit.patterns.strategy.tax.Deduction;
import nonprofit.patterns.strategy.tax.TaxDeductionStrategy;

/**
 * Donation Management. Uses the Factory (DonationMethodFactory) to process a gift, the tax
 * Strategy to compute what a receipt may certify, and the Observer EventBus to announce
 * received gifts and pledges.
 */
public class DonationService {

    /** Data shown on a printable receipt. */
    public record Receipt(Donation donation, Donor donor, LookupItem donationType,
                          LookupItem paymentMethod, Deduction deduction) {
    }

    /** One line of an annual statement. */
    public record StatementLine(Donation donation, String typeName, Deduction deduction) {
    }

    public record TaxStatement(Donor donor, int year, List<StatementLine> lines, BigDecimal total,
                               BigDecimal totalDeductible) {
    }

    private final DataStore store;
    private final DonationMethodFactory methods;
    private final EventBus bus;

    public DonationService(DataStore store, DonationMethodFactory methods, EventBus bus) {
        this.store = store;
        this.methods = methods;
        this.bus = bus;
    }

    public List<Donation> list() {
        return store.donations().all(Comparator.comparing(Donation::getDonationDate).reversed()
                .thenComparing(Comparator.comparing(Donation::getId).reversed()));
    }

    public Donation get(long donationId) {
        return store.donations().get(donationId);
    }

    public List<Donation> forDonor(long donorId) {
        return list().stream().filter(d -> d.getDonorId() == donorId).toList();
    }

    /** Validate and process a new gift with the product the factory builds for its method. */
    public Donation record(Donation donation) {
        store.donors().get(donation.getDonorId());
        LookupItem paymentMethod = store.lookup(LookupTable.PAYMENT_METHODS).get(donation.getPaymentMethodId());
        store.lookup(LookupTable.DONATION_TYPES).get(donation.getDonationTypeId());
        DonationMethod method = methods.create(paymentMethod.getExtra());
        List<String> errors = method.validate(donation);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        DonationMethod.ProcessingResult result = method.process(donation);
        donation.setStatus(result.status());
        donation.setReference(result.reference());
        donation.setCurrency(Configuration.getInstance().currency());
        if (donation.getNotes().isBlank()) {
            donation.setNotes(result.note());
        }
        store.donations().add(donation);
        bus.publish(donation.isReceived()
                ? new Events.DonationReceived(donation.getId(), donation.getDonorId(), donation.getAmount())
                : new Events.PledgeRecorded(donation.getId(), donation.getDonorId(), donation.getAmount()));
        return donation;
    }

    /** Name of the payment gateway (an Adapter around a vendor SDK) that charges card gifts now. */
    public String paymentGatewayName() {
        return methods.gateways().current().name();
    }

    /** Codes and names of the payment gateways (Adapters) the system can use. */
    public Map<String, String> paymentGateways() {
        return methods.gateways().names();
    }

    /** Switch the gateway used for card gifts until the next restart (settings file unchanged). */
    public void choosePaymentGateway(String code) {
        methods.gateways().get(code);
        Configuration.getInstance().set("payment.gateway", code);
        bus.publish(new Events.RecordChanged("Setting", 0, "set to " + code, "payment.gateway"));
    }

    public Donation markReceived(long donationId) {
        Donation donation = store.donations().get(donationId);
        if (donation.isReceived()) {
            throw new DomainException("Only pledged donations can be marked as received.");
        }
        donation.setStatus("Received");
        store.donations().update(donation);
        bus.publish(new Events.DonationReceived(donation.getId(), donation.getDonorId(), donation.getAmount()));
        return donation;
    }

    /** Put a received gift back to Pledged (used to undo "mark received"). */
    public Donation markPledged(long donationId) {
        Donation donation = store.donations().get(donationId);
        donation.setStatus("Pledged");
        store.donations().update(donation);
        bus.publish(new Events.RecordChanged("Donation", donationId, "set back to Pledged",
                donation.getAmount().toPlainString()));
        return donation;
    }

    /** Put a deleted gift back with its old id (used to undo "delete"). */
    public void restore(Donation donation) {
        store.donations().restore(donation);
        bus.publish(new Events.RecordChanged("Donation", donation.getId(), "restored",
                donation.getAmount().toPlainString()));
    }

    public void delete(long donationId) {
        Donation donation = store.donations().get(donationId);
        store.donations().delete(donationId);
        bus.publish(new Events.RecordChanged("Donation", donationId, "deleted",
                donation.getAmount().toPlainString()));
    }

    /** Strategy selection: the donation type's tax_rule chooses the TaxDeductionStrategy. */
    public Deduction deductionFor(Donation donation) {
        LookupItem type = store.lookup(LookupTable.DONATION_TYPES).get(donation.getDonationTypeId());
        return TaxDeductionStrategy.forRule(type.getExtra()).calculate(donation);
    }

    public Receipt receipt(long donationId) {
        Donation donation = store.donations().get(donationId);
        if (!donation.isReceived()) {
            throw new DomainException("A receipt can only be issued once the donation is received.");
        }
        if (donation.getReceiptNo().isBlank()) {
            String prefix = Configuration.getInstance().get("receipt.prefix", "R");
            donation.setReceiptNo(String.format("%s-%d-%06d", prefix, donation.getDonationDate().getYear(),
                    donation.getId()));
            store.donations().update(donation);
        }
        return new Receipt(donation, store.donors().get(donation.getDonorId()),
                store.lookup(LookupTable.DONATION_TYPES).get(donation.getDonationTypeId()),
                store.lookup(LookupTable.PAYMENT_METHODS).get(donation.getPaymentMethodId()),
                deductionFor(donation));
    }

    public TaxStatement taxStatement(long donorId, int year) {
        var typeNames = store.lookupNames(LookupTable.DONATION_TYPES);
        List<StatementLine> lines = forDonor(donorId).stream()
                .filter(d -> d.isReceived() && d.getDonationDate().getYear() == year)
                .map(d -> new StatementLine(d, typeNames.getOrDefault(d.getDonationTypeId(), ""), deductionFor(d)))
                .toList();
        BigDecimal total = lines.stream().map(l -> l.donation().getAmount()).reduce(Money.ZERO, BigDecimal::add);
        BigDecimal deductible = lines.stream().map(l -> l.deduction().deductible()).reduce(Money.ZERO, BigDecimal::add);
        return new TaxStatement(store.donors().get(donorId), year, lines, total, deductible);
    }
}
