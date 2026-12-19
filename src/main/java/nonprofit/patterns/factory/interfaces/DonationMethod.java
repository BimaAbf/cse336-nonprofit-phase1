package nonprofit.patterns.factory.interfaces;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import nonprofit.model.Donation;

/**
 * PATTERN: Factory | ROLE: Product (abstract). ConcreteProducts: OnlineDonationMethod,
 * ChequeDonationMethod, OfflineDonationMethod, InKindDonationMethod, PledgeDonationMethod.
 * Each way of giving validates and processes a gift differently.
 */
public abstract class DonationMethod {

    /** Outcome of processing: the status to store, the reference and a note for the user. */
    public record ProcessingResult(String status, String reference, String note) {
    }

    public List<String> validate(Donation donation) {
        List<String> errors = new ArrayList<>();
        if (donation.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Amount must be greater than zero.");
        }
        errors.addAll(extraChecks(donation));
        return errors;
    }

    /** Checks specific to this way of giving (none by default). */
    protected List<String> extraChecks(Donation donation) {
        return List.of();
    }

    public abstract ProcessingResult process(Donation donation);
}
