package nonprofit.patterns.factory.classes;

import java.util.UUID;

import nonprofit.model.Donation;
import nonprofit.patterns.factory.interfaces.DonationMethod;

/** PATTERN: Factory | ROLE: ConcreteProduct - cash or bank transfer received at the office. */
public class OfflineDonationMethod extends DonationMethod {

    @Override
    public ProcessingResult process(Donation donation) {
        String reference = donation.getReference().isBlank()
                ? "OFF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                : donation.getReference();
        return new ProcessingResult("Received", reference, "Received at the office.");
    }
}
