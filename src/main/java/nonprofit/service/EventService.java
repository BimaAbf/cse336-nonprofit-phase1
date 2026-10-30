package nonprofit.service;

import java.util.ArrayList;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Event;
import nonprofit.model.Registration;
import nonprofit.patterns.observer.DomainEvent;
import nonprofit.patterns.observer.EventBus;
import nonprofit.repository.DataStore;

/** Saves events, registers attendees and checks them in. */
public class EventService {

    private DataStore store;
    private EventBus bus;

    public EventService(DataStore store, EventBus bus) {
        this.store = store;
        this.bus = bus;
    }

    public Event save(Event e) {
        if (e.title.trim().length() == 0) {
            throw new DomainException("Title is required");
        }
        if (e.capacity < 1) {
            throw new DomainException("Capacity must be at least 1");
        }
        if (e.id == 0) {
            return store.events.add(e);
        }
        Event old = store.events.get(e.id);
        boolean changed = isChanged(old, e);
        store.events.update(e);
        if (changed) {
            bus.publish(new DomainEvent(DomainEvent.EVENT_CHANGED, "Event changed: " + e.title));
        }
        return e;
    }

    public Registration register(long eventId, String name, String email) {
        Event e = store.events.get(eventId);
        if (name == null || name.trim().length() == 0) {
            throw new DomainException("Attendee name is required");
        }
        List<Registration> existing = registrations(eventId);
        if (existing.size() >= e.capacity) {
            throw new DomainException("Event is full");
        }
        Registration r = new Registration();
        r.eventId = eventId;
        r.attendeeName = name.trim();
        r.attendeeEmail = email == null ? "" : email.trim();
        r.ticketCode = "T" + eventId + "-" + (existing.size() + 1);
        return store.registrations.add(r);
    }

    public void checkIn(long registrationId) {
        Registration r = store.registrations.get(registrationId);
        if (r.attended) {
            throw new DomainException("Already checked in");
        }
        r.attended = true;
        store.registrations.update(r);
    }

    public List<Registration> registrations(long eventId) {
        List<Registration> result = new ArrayList<Registration>();
        for (Registration r : store.registrations.all()) {
            if (r.eventId == eventId) {
                result.add(r);
            }
        }
        return result;
    }

    private boolean isChanged(Event a, Event b) {
        if (a.date != null && !a.date.equals(b.date)) {
            return true;
        }
        if (a.date == null && b.date != null) {
            return true;
        }
        return !a.location.equals(b.location) || !a.status.equals(b.status);
    }
}
