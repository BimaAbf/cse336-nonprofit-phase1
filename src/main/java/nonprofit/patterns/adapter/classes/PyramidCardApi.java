package nonprofit.patterns.adapter.classes;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * SIMULATED third-party client of a fictitious card processor, "Pyramid Card".
 * PATTERN: Adapter | ROLE: Adaptee - a very different interface from NilePay's: the request is a
 * map of text fields and the answer is one string, "APPROVED|&lt;ref&gt;" or "DECLINED|&lt;reason&gt;".
 * PyramidCardAdapter hides all of that behind our PaymentGateway interface.
 * Nothing is charged: no network, no real card.
 */
public class PyramidCardApi {

    /** Largest amount Pyramid Card accepts in one payment (EGP). */
    public static final BigDecimal LIMIT = new BigDecimal("50000");

    private final String apiKey;

    public PyramidCardApi(String apiKey) {
        this.apiKey = apiKey;
    }

    /** Fields: amount (e.g. "250.00"), currency, description. */
    public String pay(Map<String, String> fields) {
        if (apiKey == null || apiKey.isBlank()) {
            return "DECLINED|Missing API key";
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(fields.getOrDefault("amount", ""));
        } catch (NumberFormatException e) {
            return "DECLINED|Malformed amount";
        }
        if (amount.signum() <= 0) {
            return "DECLINED|Amount must be positive";
        }
        if (amount.compareTo(LIMIT) > 0) {
            return "DECLINED|Over the 50000 EGP per-payment limit";
        }
        return "APPROVED|PYR-SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
