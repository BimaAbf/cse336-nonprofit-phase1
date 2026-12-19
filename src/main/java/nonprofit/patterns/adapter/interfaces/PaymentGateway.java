package nonprofit.patterns.adapter.interfaces;

import java.math.BigDecimal;

import nonprofit.patterns.adapter.classes.PaymentResult;

/**
 * PATTERN: Adapter | ROLE: Target - the one payment interface our code is written against.
 * Client: OnlineDonationMethod (it only ever calls charge(...)).
 * Adapters: NilePayAdapter, PyramidCardAdapter. Each wraps a vendor SDK (the Adaptee) whose
 * interface is different, so switching processor is a configuration change (payment.gateway),
 * not a change to the donation code.
 */
public interface PaymentGateway {

    /** Short name shown to the user, e.g. "NilePay". */
    String name();

    /** Charge the amount once. Never throws for a decline: the result says approved or not. */
    PaymentResult charge(BigDecimal amount, String currency, String description);
}
