package nonprofit.patterns.observer.interfaces;

/**
 * PATTERN: Observer | ROLE: Observer interface. Anything that reacts to domain events
 * (audit log, dashboard counters, notifications) implements update().
 */
public interface Observer {

    void update(DomainEvent event);
}
