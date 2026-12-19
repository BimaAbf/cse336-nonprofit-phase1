package nonprofit.patterns.strategy.classes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.patterns.strategy.interfaces.MatchingStrategy;

/** PATTERN: Strategy | ROLE: ConcreteStrategy - percentage of the event's required skills. */
public class SkillMatchStrategy implements MatchingStrategy {

    @Override
    public String key() {
        return "skills";
    }

    @Override
    public String label() {
        return "Best skill match";
    }

    @Override
    public Score score(Volunteer volunteer, Event event) {
        Set<Long> required = new HashSet<>(event.getRequiredSkillIds());
        if (required.isEmpty()) {
            return new Score(new BigDecimal("50.00"), List.of("event needs no specific skill"));
        }
        Set<Long> matched = new HashSet<>(required);
        matched.retainAll(volunteer.getSkillIds());
        BigDecimal value = BigDecimal.valueOf(100L * matched.size())
                .divide(BigDecimal.valueOf(required.size()), 2, RoundingMode.HALF_UP);
        return new Score(value, List.of("has " + matched.size() + " of " + required.size()
                + " required skills"));
    }
}
