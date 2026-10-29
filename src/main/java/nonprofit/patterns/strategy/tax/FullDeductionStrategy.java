package nonprofit.patterns.strategy.tax;

import java.math.BigDecimal;
import nonprofit.model.Donation;

/** The whole amount is deductible. */
// PATTERN: Strategy | ROLE: ConcreteStrategy
public class FullDeductionStrategy implements TaxDeductionStrategy {
    public BigDecimal deductible(Donation d) {
        return d.amount;
    }
}
