package nonprofit.patterns.command.interfaces;

/**
 * PATTERN: Command | ROLE: Command (interface)
 * WHY: the main staff actions (change an event's state, register an attendee, mark attendance,
 *      assign a volunteer, delete a donation) are objects with execute() and undo(). The
 *      CommandInvoker runs them, keeps the action history and can undo the last one, without
 *      knowing what the action does. Client: NonProfitFacadeImpl creates the commands.
 *      Receivers: EventService, VolunteerService and DonationService.
 */
public interface Command {

    void execute();

    void undo();

    /** One line for the action history, e.g. "Event 'Iftar' changed from Planned to Open". */
    String description();
}
