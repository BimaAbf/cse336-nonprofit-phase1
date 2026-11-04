package nonprofit.patterns.factory.donation;

import nonprofit.model.Donation;

/** PATTERN: Factory | ROLE: ConcreteProduct - a promise to pay later (pledge tracking). */
public class PledgeDonationMethod extends DonationMethod {

    @Override
    public ProcessingResult process(Donation donation) {
        return new ProcessingResult("Pledged", donation.getReference(),
                "Promise recorded; mark it as received when it is paid.");
    }
}
