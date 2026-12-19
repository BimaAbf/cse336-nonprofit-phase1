package nonprofit.patterns.factory.classes;

import java.util.List;

import nonprofit.model.Donation;
import nonprofit.patterns.factory.interfaces.DonationMethod;

/** PATTERN: Factory | ROLE: ConcreteProduct - needs a cheque number, stays Pledged until cleared. */
public class ChequeDonationMethod extends DonationMethod {

    @Override
    protected List<String> extraChecks(Donation donation) {
        return donation.getReference().isBlank() ? List.of("Cheque number is required.") : List.of();
    }

    @Override
    public ProcessingResult process(Donation donation) {
        return new ProcessingResult("Pledged", donation.getReference(),
                "Cheque recorded; mark it as received when the bank clears it.");
    }
}
