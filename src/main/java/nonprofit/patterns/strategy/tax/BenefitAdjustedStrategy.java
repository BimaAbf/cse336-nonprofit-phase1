package nonprofit.patterns.strategy.tax;

import java.math.BigDecimal;

import nonprofit.core.Money;
import nonprofit.model.Donation;

/**
 * PATTERN: Strategy | ROLE: ConcreteStrategy - amount minus the value of what the donor received
 * (for example the dinner included in a gala ticket), never below zero.
 */
public class BenefitAdjustedStrategy implements TaxDeductionStrategy {

    @Override
    public Deduction calculate(Donation donation) {
        BigDecimal deductible = donation.getAmount().subtract(donation.getBenefitValue()).max(Money.ZERO);
        return new Deduction(Money.of(deductible),
                "Amount minus benefit received (" + donation.getBenefitValue() + ").");
    }
}
