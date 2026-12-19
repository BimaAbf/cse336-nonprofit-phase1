package nonprofit.patterns.strategy.classes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.patterns.strategy.interfaces.MatchingStrategy;

/**
 * PATTERN: Strategy | ROLE: Context - ranks active volunteers for an event with the current
 * strategy; setStrategy() swaps the algorithm at run time.
 */
public class VolunteerMatcher {

    /** All strategies, in drop-down order; the first one is the default. */
    public static final Map<String, MatchingStrategy> STRATEGIES = strategies(
            new BalancedMatchStrategy(), new SkillMatchStrategy(), new AvailabilityMatchStrategy());

    private MatchingStrategy strategy;

    public VolunteerMatcher(MatchingStrategy strategy) {
        this.strategy = strategy;
    }

    public MatchingStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(MatchingStrategy strategy) {
        this.strategy = strategy;
    }

    public List<Match> rank(List<Volunteer> volunteers, Event event, int limit) {
        List<Match> matches = new ArrayList<>();
        for (Volunteer volunteer : volunteers) {
            if (!volunteer.isActive()) {
                continue;
            }
            MatchingStrategy.Score score = strategy.score(volunteer, event);
            if (score.value().compareTo(BigDecimal.ZERO) > 0) {
                matches.add(new Match(volunteer, score.value(), score.reasons()));
            }
        }
        matches.sort(Comparator.comparing(Match::score).reversed()
                .thenComparing(m -> m.volunteer().getFullName()));
        return matches.size() > limit ? matches.subList(0, limit) : matches;
    }

    /** One ranked volunteer. */
    public record Match(Volunteer volunteer, BigDecimal score, List<String> reasons) {
    }

    private static Map<String, MatchingStrategy> strategies(MatchingStrategy... all) {
        Map<String, MatchingStrategy> map = new LinkedHashMap<>();
        for (MatchingStrategy s : all) {
            map.put(s.key(), s);
        }
        return map;
    }
}
