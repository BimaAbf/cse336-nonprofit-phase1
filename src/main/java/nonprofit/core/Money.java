package nonprofit.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Helpers for money amounts (EGP, 2 decimals). */
public class Money {
    public static final BigDecimal ZERO = new BigDecimal("0.00");

    public static BigDecimal parse(String text) {
        if (text == null || text.trim().length() == 0) {
            return ZERO;
        }
        try {
            return new BigDecimal(text.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            throw new DomainException("Amount is not a number");
        }
    }

    public static String format(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP).toPlainString() + " EGP";
    }
}
