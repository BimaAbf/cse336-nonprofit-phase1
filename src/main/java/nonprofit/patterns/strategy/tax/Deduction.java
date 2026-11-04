package nonprofit.patterns.strategy.tax;

import java.math.BigDecimal;

/** Result of a tax strategy: the deductible amount and the rule explained in one sentence. */
public record Deduction(BigDecimal deductible, String explanation) {
}
