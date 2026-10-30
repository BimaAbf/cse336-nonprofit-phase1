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
}
