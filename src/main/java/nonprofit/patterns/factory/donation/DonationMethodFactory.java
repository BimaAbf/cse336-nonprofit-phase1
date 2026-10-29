package nonprofit.patterns.factory.donation;

import nonprofit.core.DomainException;

/** Creates the donation method for a payment processor. */
// PATTERN: Factory | ROLE: Creator
public class DonationMethodFactory {
    public DonationMethod create(String processor) {
        if ("online".equals(processor)) {
            return new OnlineDonationMethod();
        }
        if ("cheque".equals(processor)) {
            return new ChequeDonationMethod();
        }
        if ("offline".equals(processor)) {
            return new OfflineDonationMethod();
        }
        if ("in_kind".equals(processor)) {
            return new InKindDonationMethod();
        }
        if ("pledge".equals(processor)) {
            return new PledgeDonationMethod();
        }
        throw new DomainException("Unknown payment processor");
    }
}
