package nonprofit.model.service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import nonprofit.core.DomainException;
import nonprofit.core.ValidationException;
import nonprofit.model.Event;
import nonprofit.model.EventRegistration;
import nonprofit.model.repository.DataStore;
import nonprofit.patterns.observer.EventBus;
import nonprofit.patterns.observer.Events;
import nonprofit.patterns.state.EventStates;

/**
 * Event Management: lifecycle (State pattern, see Event), registration, ticketing, attendance.
 * Every state change is published as EventUpdated, so attendees and volunteers are told.
 */
public class EventService {

    private final DataStore store;
    private final EventBus bus;

    public EventService(DataStore store, EventBus bus) {
        this.store = store;
        this.bus = bus;
    }

    public List<EventRegistration> registrations(long eventId) {
        return store.registrations().where(r -> r.getEventId() == eventId).stream()
                .sorted(Comparator.comparing(EventRegistration::getAttendeeName)).toList();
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
