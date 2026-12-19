package nonprofit.patterns.state.classes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nonprofit.core.DomainException;
import nonprofit.patterns.state.interfaces.EventState;

/**
 * PATTERN: State | the shared ConcreteState objects. A state holds no data of its own (the event
 * is passed to every call), so one object per state serves every event. The event stores only the
 * state's name, which keeps the saved data file small and readable.
 */
public final class EventStates {

    public static final EventState PLANNED = new PlannedState();
    public static final EventState OPEN = new OpenState();
    public static final EventState COMPLETED = new CompletedState();
    public static final EventState CANCELLED = new CancelledState();

    public static final List<EventState> ALL = List.of(PLANNED, OPEN, COMPLETED, CANCELLED);

    private EventStates() {
    }

    /** The state with this stored name; an unknown name is rejected. */
    public static EventState of(String name) {
        return ALL.stream().filter(s -> s.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("'" + name + "' is not an event status"));
    }

    /** name -> label of every state, for lists and forms. */
    public static Map<String, String> labels() {
        Map<String, String> labels = new LinkedHashMap<>();
        ALL.forEach(s -> labels.put(s.name(), s.label()));
        return labels;
    }

    /** The error a state raises for a transition it does not allow. */
    static DomainException refused(EventState state, String action, String reason) {
        return new DomainException("Cannot " + action + " this event: it is " + state.name() + ". " + reason);
    }
}
