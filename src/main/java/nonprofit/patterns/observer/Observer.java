package nonprofit.patterns.observer;

/** Anything that wants to hear about domain events. */
// PATTERN: Observer | ROLE: Observer
public interface Observer {
    void update(DomainEvent e);
}
