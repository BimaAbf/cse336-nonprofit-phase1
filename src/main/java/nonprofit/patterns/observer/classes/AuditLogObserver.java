package nonprofit.patterns.observer.classes;

import nonprofit.model.AuditEntry;
import nonprofit.model.repository.Repository;
import nonprofit.patterns.observer.interfaces.DomainEvent;
import nonprofit.patterns.observer.interfaces.Observer;

/** PATTERN: Observer | ROLE: ConcreteObserver - writes one audit-log line per domain event. */
public class AuditLogObserver implements Observer {

    private final Repository<AuditEntry> audit;

    public AuditLogObserver(Repository<AuditEntry> audit) {
        this.audit = audit;
    }

    @Override
    public void update(DomainEvent event) {
        audit.add(new AuditEntry(event.occurredAt(), event.name(), event.describe()));
    }
}
