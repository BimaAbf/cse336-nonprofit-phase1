package nonprofit.patterns.state.interfaces;

import java.util.List;

import nonprofit.model.Event;

/**
 * PATTERN: State | ROLE: State (interface)
 * ConcreteStates: PlannedState, OpenState, CompletedState, CancelledState. Context: model.Event.
 * WHY: what may happen to an event depends on where it is in its life: attendees register only
 *      while it is Open, hours are logged once it runs, nothing happens once it is Cancelled.
 *      Each state class holds the rules of its own state and chooses the next state, so Event
 *      has no if/switch on a status string, and a new state is one new class.
 *
 * The transition methods receive the Context (the event) and call event.changeState(next).
 * A transition that is not allowed in the current state throws a DomainException with the reason.
 */
public interface EventState {

    /** A transition offered on the event page: the action name and its button label. */
    record Transition(String action, String label) {
    }

    /** Stored name of the state, e.g. "Open". */
    String name();

    /** Text shown to the user, e.g. "Open for registration". */
    String label();

    // ---------------------------------------------------------------- transitions
    void open(Event event);

    void postpone(Event event);

    void complete(Event event);

    void cancel(Event event);

    // ---------------------------------------------------------------- what this state allows
    boolean canRegister();

    boolean canCheckIn();

    boolean canAssignVolunteers();

    boolean canLogHours();

    /** Planned and Open events are still to come; Completed and Cancelled ones are not. */
    boolean isUpcoming();

    /** The transitions this state allows, in the order the buttons are shown. */
    List<Transition> transitions();
}
