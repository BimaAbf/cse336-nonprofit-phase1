package nonprofit.patterns.command.classes;

import nonprofit.model.Event;
import nonprofit.model.service.EventService;
import nonprofit.patterns.command.interfaces.Command;

/**
 * PATTERN: Command | ROLE: ConcreteCommand - one lifecycle action on an event (open, postpone,
 * complete, cancel). Receiver: EventService. Undo puts back the status it had before, even if
 * the State rules would not allow that move (e.g. Completed back to Open).
 */
public class ChangeEventStateCommand implements Command {

    private final EventService events;
    private final long eventId;
    private final String action;
    private String before;
    private Event event;

    public ChangeEventStateCommand(EventService events, long eventId, String action) {
        this.events = events;
        this.eventId = eventId;
        this.action = action;
    }

    @Override
    public void execute() {
        before = events.get(eventId).getStatus();
        event = events.changeState(eventId, action);
    }

    @Override
    public void undo() {
        event = events.restoreState(eventId, before);
    }

    @Override
    public String description() {
        return "Event '" + event.getTitle() + "': " + action + " (" + before + " to " + event.getStatus() + ")";
    }

    public Event event() {
        return event;
    }
}
