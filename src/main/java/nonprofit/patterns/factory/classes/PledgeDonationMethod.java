package nonprofit.patterns.factory.classes;

import nonprofit.model.Donation;
import nonprofit.patterns.factory.interfaces.DonationMethod;

/** PATTERN: Factory | ROLE: ConcreteProduct - a promise to pay later (pledge tracking). */
public class PledgeDonationMethod extends DonationMethod {

    @Override
    public ProcessingResult process(Donation donation) {
        return new ProcessingResult("Pledged", donation.getReference(),
                "Promise recorded; mark it as received when it is paid.");
    }
}
