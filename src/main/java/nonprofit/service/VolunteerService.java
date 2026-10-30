package nonprofit.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.core.Money;
import nonprofit.model.Assignment;
import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.patterns.strategy.matching.Match;
import nonprofit.patterns.strategy.matching.MatchingStrategy;
import nonprofit.patterns.strategy.matching.VolunteerMatcher;
import nonprofit.repository.DataStore;

/** Matches volunteers to events and tracks their hours. */
public class VolunteerService {

    private DataStore store;

    public VolunteerService(DataStore store) {
        this.store = store;
    }

    public List<Match> suggest(long eventId, MatchingStrategy s) {
        Event e = store.events.get(eventId);
        List<Volunteer> candidates = new ArrayList<Volunteer>();
        for (Volunteer v : store.volunteers.all()) {
            if (!isAssigned(v.id, eventId)) {
                candidates.add(v);
            }
        }
        return new VolunteerMatcher(s).rank(candidates, e);
    }
}
