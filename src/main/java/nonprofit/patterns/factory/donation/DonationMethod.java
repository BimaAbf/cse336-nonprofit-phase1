package nonprofit.patterns.factory.donation;

import nonprofit.model.Donation;

/** A way of receiving a donation: checks it and gives its first status. */
// PATTERN: Factory | ROLE: Product
public abstract class DonationMethod {
    public abstract void validate(Donation d);

    public abstract String initialStatus();
}
