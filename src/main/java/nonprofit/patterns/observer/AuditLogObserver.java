package nonprofit.patterns.observer;

import nonprofit.model.AuditEntry;
import nonprofit.repository.DataStore;

/** Writes one audit line for every event it hears. */
// PATTERN: Observer | ROLE: ConcreteObserver
public class AuditLogObserver implements Observer {
    private DataStore store;

    public AuditLogObserver(DataStore store) {
        this.store = store;
    }

    public void update(DomainEvent e) {
        AuditEntry entry = new AuditEntry();
        entry.text = e.type + ": " + e.text;
        store.audit.add(entry);
    }
}
