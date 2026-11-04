package nonprofit.patterns.factory.donation;

import java.util.UUID;

import nonprofit.model.Donation;

/** PATTERN: Factory | ROLE: ConcreteProduct - card / mobile wallet, charged at once (simulated). */
public class OnlineDonationMethod extends DonationMethod {

    @Override
    public ProcessingResult process(Donation donation) {
        String reference = "SIM-TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        return new ProcessingResult("Received", reference,
                "Charged through the simulated online gateway (no real payment).");
    }
}
