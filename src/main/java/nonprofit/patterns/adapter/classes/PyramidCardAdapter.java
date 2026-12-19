package nonprofit.patterns.adapter.classes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import nonprofit.patterns.adapter.interfaces.PaymentGateway;

/**
 * PATTERN: Adapter (object adapter) | ROLE: Adapter
 * Target: PaymentGateway. Adaptee: PyramidCardApi (simulated vendor client).
 * Translation done here:
 *   - our three arguments -> the map of text fields Pyramid Card expects;
 *   - its "APPROVED|ref" / "DECLINED|reason" string -> our PaymentResult.
 */
public class PyramidCardAdapter implements PaymentGateway {

    private final PyramidCardApi api;

    public PyramidCardAdapter(PyramidCardApi api) {
        this.api = api;
    }

    @Override
    public String name() {
        return "Pyramid Card";
    }

    @Override
    public PaymentResult charge(BigDecimal amount, String currency, String description) {
        String answer = api.pay(Map.of(
                "amount", amount.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                "currency", currency,
                "description", description));
        String[] parts = answer.split("\\|", 2);
        String detail = parts.length > 1 ? parts[1] : "";
        if (!"APPROVED".equals(parts[0])) {
            return PaymentResult.declined(detail.isEmpty() ? "Declined by Pyramid Card" : detail + " (Pyramid Card)");
        }
        return PaymentResult.approved(detail,
                "Charged through Pyramid Card, a simulated card gateway (no real payment).");
    }
}
