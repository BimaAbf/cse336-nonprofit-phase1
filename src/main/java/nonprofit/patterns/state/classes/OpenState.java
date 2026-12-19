package nonprofit.patterns.state.classes;

import java.util.List;

import nonprofit.model.Event;
import nonprofit.patterns.state.interfaces.EventState;

/**
 * PATTERN: State | ROLE: ConcreteState - registration is open and the event can run: attendees
 * register and check in, volunteers are assigned and log hours.
 * Next: Completed, Cancelled, or back to Planned (registration closed again).
 */
public final class OpenState implements EventState {

    @Override
    public String name() {
        return "Open";
    }

    @Override
    public String label() {
        return "Open for registration";
    }

    @Override
    public void open(Event event) {
        throw EventStates.refused(this, "open", "Registration is already open.");
    }

    @Override
    public void postpone(Event event) {
        event.changeState(EventStates.PLANNED);
    }

    @Override
    public void complete(Event event) {
        event.changeState(EventStates.COMPLETED);
    }

    @Override
    public void cancel(Event event) {
        event.changeState(EventStates.CANCELLED);
    }

    @Override
    public boolean canRegister() {
        return true;
    }

    @Override
    public boolean canCheckIn() {
        return true;
    }

    @Override
    public boolean canAssignVolunteers() {
        return true;
    }

    @Override
    public boolean canLogHours() {
        return true;
    }

    @Override
    public boolean isUpcoming() {
        return true;
    }

    @Override
    public List<Transition> transitions() {
        return List.of(new Transition("complete", "Mark as completed"),
                new Transition("postpone", "Close registration (back to planning)"),
                new Transition("cancel", "Cancel event"));
    }
}
