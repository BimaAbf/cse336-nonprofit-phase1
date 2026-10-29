package nonprofit.patterns.strategy.tax;

import java.math.BigDecimal;
import nonprofit.core.Money;
import nonprofit.model.Donation;

/** Amount minus the value of what the donor got back. */
// PATTERN: Strategy | ROLE: ConcreteStrategy
public class BenefitAdjustedStrategy implements TaxDeductionStrategy {
    public BigDecimal deductible(Donation d) {
        BigDecimal result = d.amount.subtract(d.benefitValue);
        if (result.signum() < 0) {
            return Money.ZERO;
        }
        return result;
    }
}
