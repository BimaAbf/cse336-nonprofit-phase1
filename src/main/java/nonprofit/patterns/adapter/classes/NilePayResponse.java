package nonprofit.patterns.adapter.classes;

/** SIMULATED vendor type: what NilePaySdk.authorize returns (responseCode 0 = approved). */
public record NilePayResponse(int responseCode, String transactionRef, String responseText) {
}
