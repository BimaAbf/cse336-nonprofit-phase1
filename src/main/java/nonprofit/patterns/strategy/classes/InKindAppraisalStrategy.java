package nonprofit.patterns.strategy.classes;

import nonprofit.core.Money;
import nonprofit.model.Donation;
import nonprofit.patterns.strategy.interfaces.TaxDeductionStrategy;

/**
 * PATTERN: Strategy | ROLE: ConcreteStrategy - goods count at their appraised value (the amount),
 * but only once an appraisal reference has been recorded.
 */
public class InKindAppraisalStrategy implements TaxDeductionStrategy {

    @Override
    public Deduction calculate(Donation donation) {
        if (donation.getReference().isBlank()) {
            return new Deduction(Money.ZERO, "Goods not yet appraised: nothing deductible yet.");
        }
        return new Deduction(donation.getAmount(),
                "Appraised value (appraisal " + donation.getReference() + ").");
    }
}
