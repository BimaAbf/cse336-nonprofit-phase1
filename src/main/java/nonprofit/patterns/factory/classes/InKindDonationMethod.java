package nonprofit.patterns.factory.classes;

import java.util.List;

import nonprofit.model.Donation;
import nonprofit.patterns.factory.interfaces.DonationMethod;

/** PATTERN: Factory | ROLE: ConcreteProduct - donated goods; the amount is their estimated value. */
public class InKindDonationMethod extends DonationMethod {

    @Override
    protected List<String> extraChecks(Donation donation) {
        return donation.getInKindDescription().isBlank()
                ? List.of("Describe the donated goods.") : List.of();
    }

    @Override
    public ProcessingResult process(Donation donation) {
        return new ProcessingResult("Received", donation.getReference(),
                "Goods received; amount is their estimated value.");
    }
}
