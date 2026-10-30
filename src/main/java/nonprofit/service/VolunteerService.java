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

    public Assignment assign(long volunteerId, long eventId, MatchingStrategy s) {
        Volunteer v = store.volunteers.get(volunteerId);
        Event e = store.events.get(eventId);
        if (isAssigned(volunteerId, eventId)) {
            throw new DomainException("Volunteer is already assigned to this event");
        }
        Assignment a = new Assignment();
        a.volunteerId = volunteerId;
        a.eventId = eventId;
        a.matchStrategy = s.name();
        a.score = s.score(v, e);
        return store.assignments.add(a);
    }

    public void logHours(long assignmentId, BigDecimal hours) {
        if (hours.signum() <= 0) {
            throw new DomainException("Hours must be greater than zero");
        }
        Assignment a = store.assignments.get(assignmentId);
        a.hours = a.hours.add(hours).setScale(2, RoundingMode.HALF_UP);
        store.assignments.update(a);
    }

    public BigDecimal totalHours(long volunteerId) {
        BigDecimal total = Money.ZERO;
        for (Assignment a : forVolunteer(volunteerId)) {
            total = total.add(a.hours);
        }
        return total;
    }

    public List<Assignment> forEvent(long eventId) {
        List<Assignment> result = new ArrayList<Assignment>();
        for (Assignment a : store.assignments.all()) {
            if (a.eventId == eventId) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Assignment> forVolunteer(long volunteerId) {
        List<Assignment> result = new ArrayList<Assignment>();
        for (Assignment a : store.assignments.all()) {
            if (a.volunteerId == volunteerId) {
                result.add(a);
            }
        }
        return result;
    }

    private boolean isAssigned(long volunteerId, long eventId) {
        for (Assignment a : forEvent(eventId)) {
            if (a.volunteerId == volunteerId) {
                return true;
            }
        }
        return false;
    }
}
