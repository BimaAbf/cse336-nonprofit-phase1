package nonprofit.patterns.observer.classes;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import nonprofit.patterns.observer.interfaces.DomainEvent;
import nonprofit.patterns.observer.interfaces.Observer;

/**
 * PATTERN: Observer + Singleton | ROLE: Subject (keeps the observer list and notifies it on
 *          publish) and Singleton (one bus for the whole application)
 * WHY: when a donation arrives several independent things must happen: a thank-you message,
 *      an audit entry, a dashboard counter. The service that records the donation only calls
 *      publish(); a new reaction is added by subscribing a new observer, without editing it.
 *
 * Observers subscribe to an event class; subscribing to DomainEvent.class receives every event.
 */
public final class EventBus {

    private static volatile EventBus instance;

    private final Map<Class<? extends DomainEvent>, List<Observer>> observers = new ConcurrentHashMap<>();
    /** Last observer failures, newest first (shown on the System admin page). */
    private final Deque<String> failures = new ArrayDeque<>();

    private EventBus() {
    }

    public static EventBus getInstance() {
        EventBus local = instance;
        if (local == null) {
            synchronized (EventBus.class) {
                local = instance;
                if (local == null) {
                    local = new EventBus();
                    instance = local;
                }
            }
        }
        return local;
    }

    public void subscribe(Class<? extends DomainEvent> type, Observer observer) {
        List<Observer> list = observers.computeIfAbsent(type, t -> new CopyOnWriteArrayList<>());
        if (!list.contains(observer)) {
            list.add(observer);
        }
    }

    public void unsubscribe(Class<? extends DomainEvent> type, Observer observer) {
        List<Observer> list = observers.get(type);
        if (list != null) {
            list.remove(observer);
        }
    }

    /** Remove every subscription; the application calls this before wiring its observers. */
    public synchronized void unsubscribeAll() {
        observers.clear();
        failures.clear();
    }

    /** Observers interested in this event: subscribed to its class or to a parent type. */
    public List<Observer> observersOf(DomainEvent event) {
        List<Observer> interested = new ArrayList<>();
        observers.forEach((type, list) -> {
            if (type.isInstance(event)) {
                list.stream().filter(o -> !interested.contains(o)).forEach(interested::add);
            }
        });
        return interested;
    }

    /**
     * Notify every interested observer. A failing observer (for example a message that cannot
     * be sent) is recorded and skipped, so it never cancels the donation that caused the event.
     */
    public void publish(DomainEvent event) {
        for (Observer observer : observersOf(event)) {
            try {
                observer.update(event);
            } catch (RuntimeException e) {
                recordFailure(LocalDateTime.now().withNano(0) + " " + observer.getClass().getSimpleName()
                        + " failed on " + event.name() + ": " + e.getMessage());
            }
        }
    }

    private synchronized void recordFailure(String line) {
        failures.addFirst(line);
        while (failures.size() > 20) {
            failures.removeLast();
        }
    }

    public synchronized List<String> failures() {
        return List.copyOf(failures);
    }
}
