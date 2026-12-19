package nonprofit.patterns.strategy.classes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.patterns.strategy.interfaces.MatchingStrategy;

/**
 * PATTERN: Strategy | ROLE: ConcreteStrategy - 60 % skills + 40 % availability. It reuses the two
 * other strategies instead of repeating their logic.
 */
public class BalancedMatchStrategy implements MatchingStrategy {

    private static final BigDecimal SKILL_WEIGHT = new BigDecimal("0.6");
    private static final BigDecimal DAY_WEIGHT = new BigDecimal("0.4");

    private final MatchingStrategy skills = new SkillMatchStrategy();
    private final MatchingStrategy availability = new AvailabilityMatchStrategy();

    @Override
    public String key() {
        return "balanced";
    }

    @Override
    public String label() {
        return "Balanced (skills 60 %, availability 40 %)";
    }

    @Override
    public Score score(Volunteer volunteer, Event event) {
        Score skill = skills.score(volunteer, event);
        Score day = availability.score(volunteer, event);
        BigDecimal value = skill.value().multiply(SKILL_WEIGHT).add(day.value().multiply(DAY_WEIGHT))
                .setScale(2, RoundingMode.HALF_UP);
        List<String> reasons = new ArrayList<>(skill.reasons());
        reasons.addAll(day.reasons());
        return new Score(value, reasons);
    }
}
