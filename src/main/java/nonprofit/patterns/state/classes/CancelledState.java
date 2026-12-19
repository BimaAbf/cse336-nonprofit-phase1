package nonprofit.patterns.state.classes;

import java.util.List;

import nonprofit.model.Event;
import nonprofit.patterns.state.interfaces.EventState;

/**
 * PATTERN: State | ROLE: ConcreteState - the event will not take place. Nothing can be done with
 * it except reinstating it, which moves it back to Planned.
 */
public final class CancelledState implements EventState {

    private static final String REINSTATE = "Reinstate it first (back to planning).";

    @Override
    public String name() {
        return "Cancelled";
    }

    @Override
    public String label() {
        return "Cancelled";
    }

    @Override
    public void open(Event event) {
        throw EventStates.refused(this, "open", REINSTATE);
    }

    @Override
    public void postpone(Event event) {
        event.changeState(EventStates.PLANNED);
    }

    @Override
    public void complete(Event event) {
        throw EventStates.refused(this, "complete", "A cancelled event did not take place.");
    }

    @Override
    public void cancel(Event event) {
        throw EventStates.refused(this, "cancel", "It is already cancelled.");
    }

    @Override
    public boolean canRegister() {
        return false;
    }

    @Override
    public boolean canCheckIn() {
        return false;
    }

    @Override
    public boolean canAssignVolunteers() {
        return false;
    }

    @Override
    public boolean canLogHours() {
        return false;
    }

    @Override
    public boolean isUpcoming() {
        return false;
    }

    @Override
    public List<Transition> transitions() {
        return List.of(new Transition("postpone", "Reinstate (back to planning)"));
    }
}
