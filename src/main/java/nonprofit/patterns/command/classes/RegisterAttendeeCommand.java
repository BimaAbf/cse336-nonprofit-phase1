package nonprofit.patterns.command.classes;

import nonprofit.model.EventRegistration;
import nonprofit.model.service.EventService;
import nonprofit.patterns.command.interfaces.Command;

/** PATTERN: Command | ROLE: ConcreteCommand - register an attendee. Receiver: EventService. */
public class RegisterAttendeeCommand implements Command {

    private final EventService events;
    private final long eventId;
    private final String name;
    private final String email;
    private final String phone;
    private EventRegistration registration;

    public RegisterAttendeeCommand(EventService events, long eventId, String name, String email, String phone) {
        this.events = events;
        this.eventId = eventId;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    @Override
    public void execute() {
        registration = events.register(eventId, name, email, phone);
    }

    @Override
    public void undo() {
        events.cancelRegistration(registration.getId());
    }

    @Override
    public String description() {
        return "Registered " + registration.getAttendeeName() + " for event #" + eventId
                + " (ticket " + registration.getTicketCode() + ")";
    }
}
