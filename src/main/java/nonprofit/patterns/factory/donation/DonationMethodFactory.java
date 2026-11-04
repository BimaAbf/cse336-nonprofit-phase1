package nonprofit.patterns.factory.donation;

import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import nonprofit.core.DomainException;
import nonprofit.patterns.singleton.Configuration;

/**
 * PATTERN: Factory | ROLE: Factory (creator) of DonationMethod products
 * WHY: DonationService asks for "the processor of this payment method" and never names a
 *      concrete class. Configuration-driven: payment_methods.processor (look-up table) ->
 *      processor key -> class name in config/settings.properties (factory.donation.*) -> object.
 *      A new payment method row (e.g. "Instapay") that reuses a processor needs no code change.
 */
public class DonationMethodFactory {

    /** Every product class the factory can build, by the class name used in the settings. */
    private static final Map<String, Supplier<DonationMethod>> PRODUCTS = Map.of(
            "OnlineDonationMethod", OnlineDonationMethod::new,
            "ChequeDonationMethod", ChequeDonationMethod::new,
            "OfflineDonationMethod", OfflineDonationMethod::new,
            "InKindDonationMethod", InKindDonationMethod::new,
            "PledgeDonationMethod", PledgeDonationMethod::new);

    private final Map<String, String> mapping;

    public DonationMethodFactory() {
        this.mapping = Configuration.getInstance().withPrefix("factory.donation.");
    }

    public Set<String> processors() {
        return mapping.keySet();
    }

    public DonationMethod create(String processor) {
        String className = mapping.get(processor);
        Supplier<DonationMethod> product = className == null ? null : PRODUCTS.get(className);
        if (product == null) {
            throw new DomainException("No donation method is configured for processor '" + processor + "'.");
        }
        return product.get();
    }
}
