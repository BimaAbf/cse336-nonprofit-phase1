package nonprofit.patterns.state.classes;

import java.util.List;

import nonprofit.model.Event;
import nonprofit.patterns.state.interfaces.EventState;

/**
 * PATTERN: State | ROLE: ConcreteState - the event has taken place. It is final: no transition
 * is allowed. Attendance can still be corrected and volunteer hours logged, so certificates and
 * the attendance report are right.
 */
public final class CompletedState implements EventState {

    private static final String FINAL = "A completed event is final.";

    @Override
    public String name() {
        return "Completed";
    }

    @Override
    public String label() {
        return "Completed";
    }

    @Override
    public void open(Event event) {
        throw EventStates.refused(this, "open", FINAL);
    }

    @Override
    public void postpone(Event event) {
        throw EventStates.refused(this, "move back to planning", FINAL);
    }

    @Override
    public void complete(Event event) {
        throw EventStates.refused(this, "complete", "It is already completed.");
    }

    @Override
    public void cancel(Event event) {
        throw EventStates.refused(this, "cancel", FINAL);
    }

    @Override
    public boolean canRegister() {
        return false;
    }

    @Override
    public boolean canCheckIn() {
        return true;
    }

    @Override
    public boolean canAssignVolunteers() {
        return false;
    }

    @Override
    public boolean canLogHours() {
        return true;
    }

    @Override
    public boolean isUpcoming() {
        return false;
    }

    @Override
    public List<Transition> transitions() {
        return List.of();
    }
}
