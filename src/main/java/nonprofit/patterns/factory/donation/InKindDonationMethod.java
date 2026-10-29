package nonprofit.patterns.factory.donation;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;

/** Goods: needs an appraisal number. */
// PATTERN: Factory | ROLE: ConcreteProduct
public class InKindDonationMethod extends DonationMethod {
    public void validate(Donation d) {
        if (d.amount.signum() <= 0) {
            throw new DomainException("Amount must be greater than zero");
        }
        if (d.reference == null || d.reference.trim().length() == 0) {
            throw new DomainException("Appraisal number is required");
        }
    }

    public String initialStatus() {
        return "Received";
    }
}
