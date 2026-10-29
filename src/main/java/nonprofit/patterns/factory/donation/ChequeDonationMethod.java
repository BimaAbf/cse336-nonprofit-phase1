package nonprofit.patterns.factory.donation;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;

/** Cheque: needs a cheque number, stays pledged until it clears. */
// PATTERN: Factory | ROLE: ConcreteProduct
public class ChequeDonationMethod extends DonationMethod {
    public void validate(Donation d) {
        if (d.amount.signum() <= 0) {
            throw new DomainException("Amount must be greater than zero");
        }
        if (d.reference == null || d.reference.trim().length() == 0) {
            throw new DomainException("Cheque number is required");
        }
    }

    public String initialStatus() {
        return "Pledged";
    }
}
