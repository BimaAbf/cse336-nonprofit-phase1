package nonprofit.patterns.command;

import java.math.BigDecimal;

import nonprofit.model.VolunteerAssignment;
import nonprofit.model.service.VolunteerService;

/** PATTERN: Command | ROLE: ConcreteCommand - log a volunteer's hours. Receiver: VolunteerService. */
public class LogHoursCommand implements Command {

    private final VolunteerService volunteers;
    private final long assignmentId;
    private final String hours;
    private BigDecimal before;
    private VolunteerAssignment assignment;

    public LogHoursCommand(VolunteerService volunteers, long assignmentId, String hours) {
        this.volunteers = volunteers;
        this.assignmentId = assignmentId;
        this.hours = hours;
    }

    @Override
    public void execute() {
        before = volunteers.assignment(assignmentId).getHours();
        assignment = volunteers.logHours(assignmentId, hours);
    }

    @Override
    public void undo() {
        assignment = volunteers.restoreHours(assignmentId, before);
    }

    @Override
    public String description() {
        return "Logged " + assignment.getHours().toPlainString() + " hours for volunteer #"
                + assignment.getVolunteerId() + " at event #" + assignment.getEventId()
                + " (was " + before.toPlainString() + ")";
    }

    public long eventId() {
        return assignment.getEventId();
    }
}
