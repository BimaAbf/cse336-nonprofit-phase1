package nonprofit.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Money helpers: every amount is a BigDecimal with two decimals (never double). */
public final class Money {

    public static final BigDecimal ZERO = new BigDecimal("0.00");

    private Money() {
    }

    /** Parse user input such as "1,250.5" into 1250.50. Blank input means zero. */
    public static BigDecimal of(String raw) {
        if (raw == null || raw.isBlank()) {
            return ZERO;
        }
        try {
            return of(new BigDecimal(raw.replace(",", "").trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + raw + "' is not a valid amount");
        }
    }

    public static BigDecimal of(long value) {
        return of(BigDecimal.valueOf(value));
    }

    public static BigDecimal of(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static String format(BigDecimal amount, String currency) {
        return String.format("%,.2f %s", amount, currency);
    }
}
