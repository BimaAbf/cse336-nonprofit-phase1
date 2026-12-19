package nonprofit.patterns.command.classes;

import nonprofit.model.EventRegistration;
import nonprofit.model.service.EventService;
import nonprofit.patterns.command.interfaces.Command;

/** PATTERN: Command | ROLE: ConcreteCommand - check an attendee in or out. Receiver: EventService. */
public class SetAttendanceCommand implements Command {

    private final EventService events;
    private final long registrationId;
    private final boolean attended;
    private boolean before;
    private EventRegistration registration;

    public SetAttendanceCommand(EventService events, long registrationId, boolean attended) {
        this.events = events;
        this.registrationId = registrationId;
        this.attended = attended;
    }

    @Override
    public void execute() {
        before = events.registration(registrationId).isAttended();
        registration = events.setAttendance(registrationId, attended);
    }

    @Override
    public void undo() {
        registration = events.setAttendance(registrationId, before);
    }

    @Override
    public String description() {
        return (attended ? "Checked in " : "Marked absent ") + registration.getAttendeeName()
                + " at event #" + registration.getEventId();
    }

    public long eventId() {
        return registration.getEventId();
    }
}
