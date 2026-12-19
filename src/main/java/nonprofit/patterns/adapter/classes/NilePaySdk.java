package nonprofit.patterns.adapter.classes;

import java.util.UUID;

/**
 * SIMULATED third-party SDK of a fictitious Egyptian card processor, "NilePay".
 * PATTERN: Adapter | ROLE: Adaptee - its interface is not the one our code expects:
 * amounts are whole piasters (long), the merchant id is passed on every call and the result is
 * a numeric response code instead of a yes/no. We may not change this class (it "comes from the
 * vendor"), so NilePayAdapter translates our PaymentGateway calls into it.
 * Nothing is charged: no network, no real card.
 */
public class NilePaySdk {

    /** Response code for an approved authorisation. */
    public static final int APPROVED = 0;
    /** Response code: the amount is over the single-transaction limit. */
    public static final int LIMIT_EXCEEDED = 61;
    /** Response code: the request itself is malformed. */
    public static final int INVALID_REQUEST = 12;

    /** Largest amount NilePay accepts in one authorisation: 100,000.00 EGP in piasters. */
    public static final long MAX_PIASTERS = 10_000_000L;

    public NilePayResponse authorize(String merchantId, long amountInPiasters, String currencyIso, String memo) {
        if (merchantId == null || merchantId.isBlank() || amountInPiasters <= 0 || !"EGP".equals(currencyIso)) {
            return new NilePayResponse(INVALID_REQUEST, null, "Invalid merchant, amount or currency");
        }
        if (amountInPiasters > MAX_PIASTERS) {
            return new NilePayResponse(LIMIT_EXCEEDED, null, "Amount exceeds the single-transaction limit");
        }
        String reference = "NP-SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new NilePayResponse(APPROVED, reference, "Approved");
    }
}
