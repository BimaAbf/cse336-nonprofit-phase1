package nonprofit.patterns.command.classes;

import nonprofit.model.VolunteerAssignment;
import nonprofit.model.service.VolunteerService;
import nonprofit.patterns.command.interfaces.Command;

/** PATTERN: Command | ROLE: ConcreteCommand - assign a volunteer to an event. Receiver: VolunteerService. */
public class AssignVolunteerCommand implements Command {

    private final VolunteerService volunteers;
    private final long eventId;
    private final long volunteerId;
    private final String strategy;
    private VolunteerAssignment assignment;

    public AssignVolunteerCommand(VolunteerService volunteers, long eventId, long volunteerId, String strategy) {
        this.volunteers = volunteers;
        this.eventId = eventId;
        this.volunteerId = volunteerId;
        this.strategy = strategy;
    }

    @Override
    public void execute() {
        assignment = volunteers.assign(eventId, volunteerId, strategy);
    }

    @Override
    public void undo() {
        volunteers.unassign(assignment.getId());
    }

    @Override
    public String description() {
        return "Assigned volunteer #" + volunteerId + " to event #" + eventId + " (" + strategy + " matching)";
    }
}
