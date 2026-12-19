package nonprofit.model.service;

import java.util.ArrayList;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.core.ValidationException;
import nonprofit.model.LookupItem;
import nonprofit.model.repository.DataStore;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.observer.classes.EventBus;
import nonprofit.patterns.observer.classes.Events;

/** CRUD for the look-up tables managed from the admin pages. */
public class LookupService {

    private final DataStore store;
    private final EventBus bus;

    public LookupService(DataStore store, EventBus bus) {
        this.store = store;
        this.bus = bus;
    }

    public List<LookupItem> items(LookupTable table) {
        return store.lookupItems(table);
    }

    /** Only active rows are offered in forms. */
    public List<LookupItem> options(LookupTable table) {
        return items(table).stream().filter(LookupItem::isActive).toList();
    }

    public LookupItem get(LookupTable table, long id) {
        return store.lookup(table).get(id);
    }

    public void save(LookupTable table, LookupItem item) {
        validate(table, item);
        if (item.getId() == 0) {
            store.lookup(table).add(item);
            publish(table, item, "created");
        } else {
            store.lookup(table).update(item);
            publish(table, item, "updated");
        }
    }

    public void delete(LookupTable table, long id) {
        LookupItem item = get(table, id);
        if (isInUse(table, item)) {
            throw new DomainException("Cannot delete '" + item.getName()
                    + "': other records use it. Deactivate it instead.");
        }
        store.lookup(table).delete(id);
        publish(table, item, "deleted");
    }

    /** Referential integrity: a row still used by a record must not disappear. */
    private boolean isInUse(LookupTable table, LookupItem item) {
        long id = item.getId();
        return switch (table) {
            case DONATION_TYPES -> store.donations().any(d -> d.getDonationTypeId() == id);
            case PAYMENT_METHODS -> store.donations().any(d -> d.getPaymentMethodId() == id);
            case SKILLS -> store.volunteers().any(v -> v.getSkillIds().contains(id))
                    || store.events().any(e -> e.getRequiredSkillIds().contains(id));
            case EVENT_TYPES -> store.events().any(e -> e.getEventTypeId() == id);
            case NEED_CATEGORIES -> store.beneficiaries().any(b -> b.getNeedCategoryId() == id);
            case COMMUNICATION_CHANNELS -> store.donors().any(d -> d.getPreferredChannel().equals(item.getCode()));
        };
    }

    private void validate(LookupTable table, LookupItem item) {
        List<String> errors = new ArrayList<>();
        if (!item.getCode().matches("[a-z0-9_]+")) {
            errors.add("Code must use lower-case letters, digits or '_' only.");
        }
        if (item.getName().isBlank()) {
            errors.add("Name is required.");
        }
        if (store.lookup(table).any(other -> other.getCode().equals(item.getCode()) && other.getId() != item.getId())) {
            errors.add("Code '" + item.getCode() + "' already exists.");
        }
        if (table.hasExtra() && !table.extraChoices().containsKey(item.getExtra())) {
            errors.add(table.extraLabel() + " must be one of " + table.extraChoices().keySet() + ".");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private void publish(LookupTable table, LookupItem item, String change) {
        bus.publish(new Events.RecordChanged(table.title(), item.getId(), change, item.getName()));
    }
}
