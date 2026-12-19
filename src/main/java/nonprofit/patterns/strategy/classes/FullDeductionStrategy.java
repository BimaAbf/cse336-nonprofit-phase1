package nonprofit.patterns.strategy.classes;

import nonprofit.model.Donation;
import nonprofit.patterns.strategy.interfaces.TaxDeductionStrategy;

/** PATTERN: Strategy | ROLE: ConcreteStrategy - the whole amount is deductible. */
public class FullDeductionStrategy implements TaxDeductionStrategy {

    @Override
    public Deduction calculate(Donation donation) {
        return new Deduction(donation.getAmount(), "Full amount is deductible.");
    }
}
