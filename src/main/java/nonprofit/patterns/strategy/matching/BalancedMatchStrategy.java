package nonprofit.patterns.strategy.matching;

import nonprofit.model.Event;
import nonprofit.model.Volunteer;

/** 60% skills plus 40% availability. */
// PATTERN: Strategy | ROLE: ConcreteStrategy
public class BalancedMatchStrategy implements MatchingStrategy {
    private MatchingStrategy skills = new SkillMatchStrategy();
    private MatchingStrategy availability = new AvailabilityMatchStrategy();

    public int score(Volunteer v, Event e) {
        return (skills.score(v, e) * 60 + availability.score(v, e) * 40) / 100;
    }

    public String name() {
        return "Balanced";
    }
}
