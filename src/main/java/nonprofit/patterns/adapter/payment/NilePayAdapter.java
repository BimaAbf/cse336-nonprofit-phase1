package nonprofit.patterns.adapter.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;

import nonprofit.vendor.payment.NilePayResponse;
import nonprofit.vendor.payment.NilePaySdk;

/**
 * PATTERN: Adapter (object adapter) | ROLE: Adapter
 * Target: PaymentGateway. Adaptee: NilePaySdk (simulated vendor SDK).
 * Translation done here:
 *   - amount: BigDecimal pounds -> long piasters (x100);
 *   - the merchant id from the settings is added to every call;
 *   - NilePay's numeric response code -> our approved / declined PaymentResult.
 * The adaptee is held by composition, as in Lab 6 (Java has no multiple inheritance, so the
 * class adapter variant is not possible).
 */
public class NilePayAdapter implements PaymentGateway {

    private final NilePaySdk sdk;
    private final String merchantId;

    public NilePayAdapter(NilePaySdk sdk, String merchantId) {
        this.sdk = sdk;
        this.merchantId = merchantId;
    }

    @Override
    public String name() {
        return "NilePay";
    }

    @Override
    public PaymentResult charge(BigDecimal amount, String currency, String description) {
        long piasters = amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
        NilePayResponse response = sdk.authorize(merchantId, piasters, currency, description);
        if (response.responseCode() != NilePaySdk.APPROVED) {
            return PaymentResult.declined(response.responseText() + " (NilePay code " + response.responseCode() + ")");
        }
        return PaymentResult.approved(response.transactionRef(),
                "Charged through NilePay, a simulated card gateway (no real payment).");
    }
}
