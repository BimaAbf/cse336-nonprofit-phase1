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

/** Event Management: registration, ticketing and attendance. */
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
        if (!event.isOpen()) {
            throw new DomainException("Registration is closed: the event is '" + event.getStatus() + "'.");
        }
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
        registration.setAttended(attended);
        store.registrations().update(registration);
        return registration;
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
