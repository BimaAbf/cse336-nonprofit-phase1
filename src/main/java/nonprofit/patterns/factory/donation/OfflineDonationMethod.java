package nonprofit.patterns.factory.donation;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;

/** Cash or bank transfer: money arrives at once. */
// PATTERN: Factory | ROLE: ConcreteProduct
public class OfflineDonationMethod extends DonationMethod {
    public void validate(Donation d) {
        if (d.amount.signum() <= 0) {
            throw new DomainException("Amount must be greater than zero");
        }
    }

    public String initialStatus() {
        return "Received";
    }
}
