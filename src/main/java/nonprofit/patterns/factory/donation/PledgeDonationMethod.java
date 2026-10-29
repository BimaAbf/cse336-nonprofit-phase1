package nonprofit.patterns.factory.donation;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;

/** A promise to pay later. */
// PATTERN: Factory | ROLE: ConcreteProduct
public class PledgeDonationMethod extends DonationMethod {
    public void validate(Donation d) {
        if (d.amount.signum() <= 0) {
            throw new DomainException("Amount must be greater than zero");
        }
    }

    public String initialStatus() {
        return "Pledged";
    }
}
