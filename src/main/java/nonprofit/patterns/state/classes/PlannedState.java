package nonprofit.patterns.state.classes;

import java.util.List;

import nonprofit.model.Event;
import nonprofit.patterns.state.interfaces.EventState;

/**
 * PATTERN: State | ROLE: ConcreteState - the event is being prepared. Volunteers can already be
 * assigned, but attendees cannot register yet. Next: Open, or Cancelled.
 */
public final class PlannedState implements EventState {

    @Override
    public String name() {
        return "Planned";
    }

    @Override
    public String label() {
        return "Planned";
    }

    @Override
    public void open(Event event) {
        event.changeState(EventStates.OPEN);
    }

    @Override
    public void postpone(Event event) {
        throw EventStates.refused(this, "move back to planning", "It is already being planned.");
    }

    @Override
    public void complete(Event event) {
        throw EventStates.refused(this, "complete", "Open it for registration first.");
    }

    @Override
    public void cancel(Event event) {
        event.changeState(EventStates.CANCELLED);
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
        return true;
    }

    @Override
    public boolean canLogHours() {
        return false;
    }

    @Override
    public boolean isUpcoming() {
        return true;
    }

    @Override
    public List<Transition> transitions() {
        return List.of(new Transition("open", "Open registration"), new Transition("cancel", "Cancel event"));
    }
}
