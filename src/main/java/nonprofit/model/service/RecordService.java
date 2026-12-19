package nonprofit.model.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Editable;
import nonprofit.model.Entity;
import nonprofit.model.Event;
import nonprofit.model.repository.DataStore;
import nonprofit.model.repository.Repository;
import nonprofit.model.spec.EntitySpec;
import nonprofit.model.spec.EntitySpecs;
import nonprofit.patterns.observer.classes.EventBus;
import nonprofit.patterns.observer.classes.Events;

/**
 * Create / update / delete behind the generic CRUD pages. Every change is published as a
 * RecordChanged event; changes to an event's date, place or status also publish EventUpdated
 * so the attendees and volunteers are told.
 */
public class RecordService {

    private final DataStore store;
    private final EventBus bus;

    public RecordService(DataStore store, EventBus bus) {
        this.store = store;
        this.bus = bus;
    }

    @SuppressWarnings("unchecked")
    public Repository<Entity> repository(EntitySpec spec) {
        Repository<?> repository = switch (spec.key()) {
            case "donors" -> store.donors();
            case "volunteers" -> store.volunteers();
            case "events" -> store.events();
            case "beneficiaries" -> store.beneficiaries();
            default -> throw new IllegalArgumentException(spec.key());
        };
        return (Repository<Entity>) repository;
    }

    public List<Entity> list(EntitySpec spec) {
        return repository(spec).all(Comparator.comparing(e -> EntitySpec.editable(e).label()));
    }

    public Entity get(EntitySpec spec, long id) {
        return repository(spec).get(id);
    }

    public void create(EntitySpec spec, Entity entity) {
        repository(spec).add(entity);
        publish(spec, entity, "created");
    }

    public void update(EntitySpec spec, Entity entity) {
        Entity before = repository(spec).get(entity.getId());
        repository(spec).update(entity);
        publish(spec, entity, "updated");
        if (entity instanceof Event event) {
            announceEventChanges((Event) before, event);
        }
    }

    public void delete(EntitySpec spec, long id) {
        Entity entity = repository(spec).get(id);
        if (spec == EntitySpecs.DONORS && store.donations().any(d -> d.getDonorId() == id)) {
            throw new DomainException("Cannot delete this donor: donations are recorded for them.");
        }
        switch (spec.key()) {
            case "volunteers" -> store.assignments().deleteWhere(a -> a.getVolunteerId() == id);
            case "events" -> {
                store.assignments().deleteWhere(a -> a.getEventId() == id);
                store.registrations().deleteWhere(r -> r.getEventId() == id);
            }
            case "beneficiaries" -> store.distributions().deleteWhere(d -> d.getBeneficiaryId() == id);
            default -> { }
        }
        repository(spec).delete(id);
        publish(spec, entity, "deleted");
    }

    private void announceEventChanges(Event before, Event after) {
        List<Events.Change> changes = new ArrayList<>();
        addChange(changes, "Start", before.startText(), after.startText());
        addChange(changes, "Location", before.getLocation(), after.getLocation());
        addChange(changes, "Status", before.getStatus(), after.getStatus());
        if (!changes.isEmpty()) {
            bus.publish(new Events.EventUpdated(after.getId(), after.getTitle(), changes));
        }
    }

    private static void addChange(List<Events.Change> changes, String field, String before, String after) {
        if (!before.equals(after)) {
            changes.add(new Events.Change(field, before, after));
        }
    }

    private void publish(EntitySpec spec, Entity entity, String change) {
        bus.publish(new Events.RecordChanged(spec.singular(), entity.getId(), change,
                ((Editable) entity).label()));
    }
}
