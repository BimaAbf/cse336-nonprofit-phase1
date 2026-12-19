package nonprofit.patterns.adapter.classes;

/** What every PaymentGateway returns, whatever the vendor's own answer looked like. */
public record PaymentResult(boolean approved, String transactionId, String message) {

    public static PaymentResult approved(String transactionId, String message) {
        return new PaymentResult(true, transactionId, message);
    }

    public static PaymentResult declined(String reason) {
        return new PaymentResult(false, "", reason);
    }
}
