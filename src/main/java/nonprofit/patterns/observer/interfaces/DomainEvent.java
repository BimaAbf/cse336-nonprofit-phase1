package nonprofit.patterns.observer.interfaces;

import java.time.LocalDateTime;

/**
 * PATTERN: Observer | ROLE: the notification passed from the Subject (EventBus) to each
 *          Observer's update(event). The concrete events are in Events.java.
 * WHY: each event names one thing that happened. Publishers only describe what happened;
 *      they do not know who reacts.
 */
public interface DomainEvent {

    LocalDateTime occurredAt();

    String describe();

    default String name() {
        return getClass().getSimpleName();
    }
}
