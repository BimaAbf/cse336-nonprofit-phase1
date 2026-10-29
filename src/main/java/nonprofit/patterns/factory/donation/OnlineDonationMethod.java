package nonprofit.patterns.factory.donation;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;

/** Card or online payment: money arrives at once. */
// PATTERN: Factory | ROLE: ConcreteProduct
public class OnlineDonationMethod extends DonationMethod {
    public void validate(Donation d) {
        if (d.amount.signum() <= 0) {
            throw new DomainException("Amount must be greater than zero");
        }
    }

    public String initialStatus() {
        return "Received";
    }
}
