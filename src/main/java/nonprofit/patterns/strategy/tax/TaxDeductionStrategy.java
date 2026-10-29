package nonprofit.patterns.strategy.tax;

import java.math.BigDecimal;
import nonprofit.model.Donation;

/** One way of working out the tax-deductible part of a donation. */
// PATTERN: Strategy | ROLE: Strategy
public interface TaxDeductionStrategy {
    BigDecimal deductible(Donation d);
}
