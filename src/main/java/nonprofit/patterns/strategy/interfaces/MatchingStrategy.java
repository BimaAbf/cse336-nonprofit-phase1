package nonprofit.patterns.strategy.interfaces;

import java.math.BigDecimal;
import java.util.List;

import nonprofit.model.Event;
import nonprofit.model.Volunteer;

/**
 * PATTERN: Strategy | ROLE: Strategy interface. ConcreteStrategies: SkillMatchStrategy,
 *          AvailabilityMatchStrategy, BalancedMatchStrategy. Context: VolunteerMatcher.
 * WHY: coordinators fill events differently: a medical convoy needs the right skills first,
 *      a food drive needs whoever is free that day. The event page lets the coordinator pick
 *      the strategy from a drop-down; the matcher code stays the same.
 */
public interface MatchingStrategy {

    /** Short key used in URLs and stored on the assignment, e.g. "skills". */
    String key();

    /** Text shown in the drop-down. */
    String label();

    /** Score from 0 to 100 plus the human-readable reasons. */
    Score score(Volunteer volunteer, Event event);

    record Score(BigDecimal value, List<String> reasons) {
    }
}
