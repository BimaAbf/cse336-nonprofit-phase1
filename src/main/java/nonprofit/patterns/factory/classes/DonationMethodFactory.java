package nonprofit.patterns.factory.classes;

import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import nonprofit.core.DomainException;
import nonprofit.patterns.adapter.classes.PaymentGateways;
import nonprofit.patterns.factory.interfaces.DonationMethod;
import nonprofit.patterns.singleton.classes.Configuration;

/**
 * PATTERN: Factory | ROLE: Factory (creator) of DonationMethod products
 * WHY: DonationService asks for "the processor of this payment method" and never names a
 *      concrete class. Configuration-driven: payment_methods.processor (look-up table) ->
 *      processor key -> class name in config/settings.properties (factory.donation.*) -> object.
 *      A new payment method row (e.g. "Instapay") that reuses a processor needs no code change.
 *      Online gifts get the payment gateway chosen in the settings (payment.gateway): an Adapter
 *      around a vendor SDK, see patterns.adapter.payment.
 */
public class DonationMethodFactory {

    /** Every product class the factory can build, by the class name used in the settings. */
    private final Map<String, Supplier<DonationMethod>> products;
    private final Map<String, String> mapping;
    private final PaymentGateways gateways;

    public DonationMethodFactory() {
        this(new PaymentGateways());
    }

    public DonationMethodFactory(PaymentGateways gateways) {
        this.gateways = gateways;
        this.mapping = Configuration.getInstance().withPrefix("factory.donation.");
        this.products = Map.of(
                "OnlineDonationMethod", () -> new OnlineDonationMethod(gateways.current()),
                "ChequeDonationMethod", ChequeDonationMethod::new,
                "OfflineDonationMethod", OfflineDonationMethod::new,
                "InKindDonationMethod", InKindDonationMethod::new,
                "PledgeDonationMethod", PledgeDonationMethod::new);
    }

    public PaymentGateways gateways() {
        return gateways;
    }

    public Set<String> processors() {
        return mapping.keySet();
    }

    public DonationMethod create(String processor) {
        String className = mapping.get(processor);
        Supplier<DonationMethod> product = className == null ? null : products.get(className);
        if (product == null) {
            throw new DomainException("No donation method is configured for processor '" + processor + "'.");
        }
        return product.get();
    }
}
