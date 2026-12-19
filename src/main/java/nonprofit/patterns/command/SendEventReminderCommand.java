package nonprofit.patterns.command;

import java.util.List;

import nonprofit.model.Message;
import nonprofit.model.service.CommunicationService;

/**
 * PATTERN: Command | ROLE: ConcreteCommand - remind attendees and volunteers of an upcoming event.
 * Receiver: CommunicationService. Sent messages cannot be recalled, so this command is not
 * undoable: the invoker lists it in the history and skips it when undoing.
 */
public class SendEventReminderCommand implements Command {

    private final CommunicationService communication;
    private final long eventId;
    private List<Message> log = List.of();

    public SendEventReminderCommand(CommunicationService communication, long eventId) {
        this.communication = communication;
        this.eventId = eventId;
    }

    @Override
    public void execute() {
        log = communication.sendEventReminder(eventId);
    }

    @Override
    public void undo() {
        throw new UnsupportedOperationException("Messages already sent cannot be recalled.");
    }

    @Override
    public boolean isUndoable() {
        return false;
    }

    @Override
    public String description() {
        return "Sent reminders for event #" + eventId + " (" + sent() + " of " + log.size() + " delivered)";
    }

    public long sent() {
        return log.stream().filter(Message::isSent).count();
    }

    public int attempts() {
        return log.size();
    }
}
