package nonprofit.patterns.strategy.interfaces;

import java.util.Map;

import nonprofit.model.Donation;
import nonprofit.patterns.strategy.classes.BenefitAdjustedStrategy;
import nonprofit.patterns.strategy.classes.Deduction;
import nonprofit.patterns.strategy.classes.FullDeductionStrategy;
import nonprofit.patterns.strategy.classes.InKindAppraisalStrategy;

/**
 * PATTERN: Strategy | ROLE: Strategy interface. ConcreteStrategies: FullDeductionStrategy,
 *          InKindAppraisalStrategy, BenefitAdjustedStrategy. Context: DonationService
 *          (receipt and annual tax statement).
 * WHY: the deductible amount printed on a receipt depends on the kind of gift. Cash is fully
 *      deductible, goods count once appraised, and a gala ticket counts minus the dinner the
 *      donor received. The donation type's look-up row stores which rule applies (tax_rule),
 *      so the admin changes the rule on the look-up page, not in code.
 * NOTE: simplified, illustrative rules for a course project, not tax advice.
 */
public interface TaxDeductionStrategy {

    Deduction calculate(Donation donation);

    Map<String, TaxDeductionStrategy> BY_RULE = Map.of(
            "full", new FullDeductionStrategy(),
            "in_kind", new InKindAppraisalStrategy(),
            "benefit", new BenefitAdjustedStrategy());

    /** The strategy for a donation type's tax_rule; unknown rules fall back to "full". */
    static TaxDeductionStrategy forRule(String rule) {
        return BY_RULE.getOrDefault(rule, BY_RULE.get("full"));
    }
}
