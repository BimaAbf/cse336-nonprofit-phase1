package nonprofit.patterns.factory.classes;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;
import nonprofit.patterns.adapter.classes.PaymentResult;
import nonprofit.patterns.adapter.interfaces.PaymentGateway;
import nonprofit.patterns.factory.interfaces.DonationMethod;
import nonprofit.patterns.singleton.classes.Configuration;

/**
 * PATTERN: Factory | ROLE: ConcreteProduct - card / mobile wallet, charged at once.
 * PATTERN: Adapter | ROLE: Client - it charges the card through the PaymentGateway interface
 * (Target) only, so it works unchanged with any adapted vendor SDK (NilePay, Pyramid Card).
 */
public class OnlineDonationMethod extends DonationMethod {

    private final PaymentGateway gateway;

    public OnlineDonationMethod(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public ProcessingResult process(Donation donation) {
        PaymentResult result = gateway.charge(donation.getAmount(), Configuration.getInstance().currency(),
                "Donation to " + Configuration.getInstance().get("organisation.name"));
        if (!result.approved()) {
            throw new DomainException("The card payment was declined by " + gateway.name() + ": "
                    + result.message() + ". Nothing was recorded.");
        }
        return new ProcessingResult("Received", result.transactionId(), result.message());
    }
}
