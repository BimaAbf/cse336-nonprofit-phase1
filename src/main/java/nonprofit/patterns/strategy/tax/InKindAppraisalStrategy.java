package nonprofit.patterns.strategy.tax;

import java.math.BigDecimal;
import nonprofit.core.Money;
import nonprofit.model.Donation;

/** Deductible only when an appraisal reference exists. */
// PATTERN: Strategy | ROLE: ConcreteStrategy
public class InKindAppraisalStrategy implements TaxDeductionStrategy {
    public BigDecimal deductible(Donation d) {
        if (d.reference == null || d.reference.trim().length() == 0) {
            return Money.ZERO;
        }
        return d.amount;
    }
}
