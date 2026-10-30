package nonprofit.patterns.strategy.matching;

import nonprofit.model.Event;
import nonprofit.model.Volunteer;

/** One way of scoring how well a volunteer fits an event (0-100). */
// PATTERN: Strategy | ROLE: Strategy
public interface MatchingStrategy {
    int score(Volunteer v, Event e);

    String name();
}
