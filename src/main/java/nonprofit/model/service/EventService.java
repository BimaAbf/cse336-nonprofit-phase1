package nonprofit.model.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import nonprofit.core.DomainException;
import nonprofit.core.ValidationException;
import nonprofit.model.Event;
import nonprofit.model.EventRegistration;
import nonprofit.model.repository.DataStore;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.observer.classes.EventBus;
import nonprofit.patterns.observer.classes.Events;
import nonprofit.patterns.state.classes.EventStates;

/**
 * Event Management: lifecycle (State pattern, see Event), registration, ticketing, attendance.
 * Every state change is published as EventUpdated, so attendees and volunteers are told.
 */
public class EventService {

    /** A volunteer on the attendance report. */
    public record VolunteerLine(String name, BigDecimal hours) {
    }

    /** Everything the attendance report of one event shows. */
    public record AttendanceSheet(Event event, String eventType, List<EventRegistration> registrations,
                                  List<VolunteerLine> volunteers) {
    }

    private final DataStore store;
    private final EventBus bus;

    public EventService(DataStore store, EventBus bus) {
        this.store = store;
        this.bus = bus;
    }

    public Event get(long eventId) {
        return store.events().get(eventId);
    }

    public EventRegistration registration(long registrationId) {
        return store.registrations().get(registrationId);
    }

    public List<EventRegistration> registrations(long eventId) {
        return store.registrations().where(r -> r.getEventId() == eventId).stream()
                .sorted(Comparator.comparing(EventRegistration::getAttendeeName)).toList();
    }

    public AttendanceSheet attendanceSheet(long eventId) {
        Event event = store.events().get(eventId);
        List<VolunteerLine> volunteers = store.assignments().where(a -> a.getEventId() == eventId).stream()
                .map(a -> new VolunteerLine(store.volunteers().get(a.getVolunteerId()).getFullName(), a.getHours()))
                .sorted(Comparator.comparing(VolunteerLine::name)).toList();
        return new AttendanceSheet(event, store.lookup(LookupTable.EVENT_TYPES).get(event.getEventTypeId()).getName(),
                registrations(eventId), volunteers);
    }

    public EventRegistration register(long eventId, String name, String email, String phone) {
        Event event = store.events().get(eventId);
        event.requireRegistrationOpen();
        if (registrations(eventId).size() >= event.getCapacity()) {
            throw new DomainException("The event is full.");
        }
        if (name == null || name.isBlank() || (blank(email) && blank(phone))) {
            throw new ValidationException(List.of("Name and an email or phone number are required."));
        }
        String ticket = "EV" + eventId + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        EventRegistration registration = store.registrations()
                .add(new EventRegistration(eventId, name, email, phone, ticket));
        bus.publish(new Events.AttendeeRegistered(eventId, registration.getId()));
        return registration;
    }

    public EventRegistration setAttendance(long registrationId, boolean attended) {
        EventRegistration registration = store.registrations().get(registrationId);
        store.events().get(registration.getEventId()).requireCheckIn();
        registration.setAttended(attended);
        store.registrations().update(registration);
        return registration;
    }

    /** Remove a registration (used to undo "register"). */
    public void cancelRegistration(long registrationId) {
        EventRegistration registration = store.registrations().get(registrationId);
        store.registrations().delete(registrationId);
        bus.publish(new Events.RecordChanged("Registration", registrationId, "cancelled",
                registration.getAttendeeName()));
    }

    /**
     * Run one lifecycle action (open, postpone, complete, cancel). The event's current State
     * object decides whether it is allowed and which state comes next.
     */
    public Event changeState(long eventId, String action) {
        Event event = store.events().get(eventId);
        String before = event.getStatus();
        switch (action) {
            case "open" -> event.open();
            case "postpone" -> event.postpone();
            case "complete" -> event.complete();
            case "cancel" -> event.cancel();
            default -> throw new DomainException("Unknown event action '" + action + "'.");
        }
        return saveState(event, before);
    }

    /** Put an event back into an earlier state without the transition rules (used by undo). */
    public Event restoreState(long eventId, String status) {
        Event event = store.events().get(eventId);
        String before = event.getStatus();
        event.changeState(EventStates.of(status));
        return saveState(event, before);
    }

    private Event saveState(Event event, String before) {
        store.events().update(event);
        if (!before.equals(event.getStatus())) {
            bus.publish(new Events.EventUpdated(event.getId(), event.getTitle(),
                    List.of(new Events.Change("Status", before, event.getStatus()))));
        }
        return event;
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
