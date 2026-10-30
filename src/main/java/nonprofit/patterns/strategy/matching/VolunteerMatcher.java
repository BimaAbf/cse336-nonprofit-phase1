package nonprofit.patterns.strategy.matching;

import java.util.ArrayList;
import java.util.List;
import nonprofit.model.Event;
import nonprofit.model.Volunteer;

/** Ranks volunteers using whichever strategy is set. */
// PATTERN: Strategy | ROLE: Context
public class VolunteerMatcher {
    private MatchingStrategy strategy;

    public VolunteerMatcher(MatchingStrategy s) {
        this.strategy = s;
    }

    public void setStrategy(MatchingStrategy s) {
        this.strategy = s;
    }

    public List<Match> rank(List<Volunteer> candidates, Event e) {
        List<Match> result = new ArrayList<Match>();
        for (int i = 0; i < candidates.size(); i++) {
            Match m = new Match();
            m.volunteer = candidates.get(i);
            m.score = strategy.score(m.volunteer, e);
            int pos = result.size();
            while (pos > 0 && result.get(pos - 1).score < m.score) {
                pos--;
            }
            result.add(pos, m);
        }
        return result;
    }
}
