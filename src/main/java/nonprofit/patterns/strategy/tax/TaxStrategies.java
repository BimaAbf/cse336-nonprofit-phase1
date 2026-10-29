package nonprofit.patterns.strategy.tax;

/** Picks the tax strategy for a rule name. */
public class TaxStrategies {
    public static TaxDeductionStrategy forRule(String rule) {
        if ("in_kind".equals(rule)) {
            return new InKindAppraisalStrategy();
        }
        if ("benefit".equals(rule)) {
            return new BenefitAdjustedStrategy();
        }
        return new FullDeductionStrategy();
    }
}
