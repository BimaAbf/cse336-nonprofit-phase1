package nonprofit.model.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import nonprofit.core.DomainException;
import nonprofit.core.Money;
import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.model.VolunteerAssignment;
import nonprofit.model.repository.DataStore;
import nonprofit.patterns.observer.EventBus;
import nonprofit.patterns.observer.Events;
import nonprofit.patterns.state.EventStates;
import nonprofit.patterns.strategy.matching.MatchingStrategy;
import nonprofit.patterns.strategy.matching.VolunteerMatcher;

/** Volunteer Management: matching (Strategy), assignment and hours. */
public class VolunteerService {

    /** One completed event a volunteer worked at, for the certificate. */
    public record ServiceLine(Event event, BigDecimal hours) {
    }

    /** What a volunteer certificate certifies: hours on events that actually took place. */
    public record ServiceRecord(Volunteer volunteer, List<ServiceLine> lines, BigDecimal totalHours) {
    }

    private final DataStore store;
    private final EventBus bus;
    private final VolunteerMatcher matcher = new VolunteerMatcher(strategy("balanced"));

    public VolunteerService(DataStore store, EventBus bus) {
        this.store = store;
        this.bus = bus;
    }

    public static MatchingStrategy strategy(String key) {
        return VolunteerMatcher.STRATEGIES.getOrDefault(key, VolunteerMatcher.STRATEGIES.get("balanced"));
    }

    /** Rank active volunteers who are not yet assigned to the event, with the chosen strategy. */
    public List<VolunteerMatcher.Match> suggest(long eventId, String strategyKey) {
        Event event = store.events().get(eventId);
        Set<Long> assigned = assignmentsForEvent(eventId).stream()
                .map(VolunteerAssignment::getVolunteerId).collect(Collectors.toSet());
        List<Volunteer> candidates = store.volunteers().where(v -> !assigned.contains(v.getId()));
        matcher.setStrategy(strategy(strategyKey));
        return matcher.rank(candidates, event, 10);
    }

    public VolunteerAssignment assignment(long assignmentId) {
        return store.assignments().get(assignmentId);
    }

    public List<VolunteerAssignment> assignmentsForEvent(long eventId) {
        return store.assignments().where(a -> a.getEventId() == eventId);
    }

    public List<VolunteerAssignment> assignmentsForVolunteer(long volunteerId) {
        return store.assignments().where(a -> a.getVolunteerId() == volunteerId);
    }

    public VolunteerAssignment assign(long eventId, long volunteerId, String strategyKey) {
        Event event = store.events().get(eventId);
        event.requireVolunteerAssignment();
        if (assignmentsForEvent(eventId).stream().anyMatch(a -> a.getVolunteerId() == volunteerId)) {
            throw new DomainException("This volunteer is already assigned to the event.");
        }
        Volunteer volunteer = store.volunteers().get(volunteerId);
        MatchingStrategy strategy = strategy(strategyKey);
        BigDecimal score = strategy.score(volunteer, event).value();
        VolunteerAssignment assignment = store.assignments()
                .add(new VolunteerAssignment(volunteerId, eventId, strategy.key(), score));
        bus.publish(new Events.VolunteerAssigned(assignment.getId(), volunteerId, eventId));
        return assignment;
    }

    public VolunteerAssignment logHours(long assignmentId, String hoursText) {
        BigDecimal hours = Money.of(hoursText);
        if (hours.signum() <= 0 || hours.compareTo(new BigDecimal("24")) > 0) {
            throw new DomainException("Hours must be between 0 and 24 for one event.");
        }
        VolunteerAssignment assignment = store.assignments().get(assignmentId);
        store.events().get(assignment.getEventId()).requireHoursLogging();
        assignment.setHours(hours);
        store.assignments().update(assignment);
        bus.publish(new Events.HoursLogged(assignmentId, assignment.getVolunteerId(), hours));
        return assignment;
    }

    /** Remove an assignment (used to undo "assign"). */
    public void unassign(long assignmentId) {
        VolunteerAssignment assignment = store.assignments().get(assignmentId);
        store.assignments().delete(assignmentId);
        bus.publish(new Events.RecordChanged("Volunteer assignment", assignmentId, "removed",
                store.volunteers().get(assignment.getVolunteerId()).getFullName()));
    }

    /** Put back the hours an assignment had before (used to undo "log hours"; 0 is allowed). */
    public VolunteerAssignment restoreHours(long assignmentId, BigDecimal hours) {
        VolunteerAssignment assignment = store.assignments().get(assignmentId);
        assignment.setHours(hours);
        store.assignments().update(assignment);
        bus.publish(new Events.RecordChanged("Volunteer assignment", assignmentId, "hours restored to "
                + hours.toPlainString(), store.volunteers().get(assignment.getVolunteerId()).getFullName()));
        return assignment;
    }

    /** Hours on Completed events only: planned or cancelled events are not certified. */
    public ServiceRecord serviceRecord(long volunteerId) {
        Volunteer volunteer = store.volunteers().get(volunteerId);
        List<ServiceLine> lines = assignmentsForVolunteer(volunteerId).stream()
                .filter(a -> a.getHours().signum() > 0)
                .map(a -> new ServiceLine(store.events().get(a.getEventId()), a.getHours()))
                .filter(l -> l.event().getStatus().equals(EventStates.COMPLETED.name()))
                .sorted(Comparator.comparing((ServiceLine l) -> l.event().getStartAt()))
                .toList();
        return new ServiceRecord(volunteer, lines,
                lines.stream().map(ServiceLine::hours).reduce(Money.ZERO, BigDecimal::add));
    }

    public BigDecimal totalHours(long volunteerId) {
        return assignmentsForVolunteer(volunteerId).stream().map(VolunteerAssignment::getHours)
                .reduce(Money.ZERO, BigDecimal::add);
    }
}
