package nonprofit.patterns.command;

/**
 * PATTERN: Command | ROLE: Command (interface)
 * WHY: every staff action that changes data (open an event, assign a volunteer, mark a gift
 *      received...) is an object with execute() and undo(). The CommandInvoker runs it, keeps it
 *      in the action history and can undo the last one, without knowing what the action does.
 *      Client: the controllers create the commands. Receivers: the services (EventService,
 *      VolunteerService, DonationService, BeneficiaryService, CommunicationService).
 */
public interface Command {

    void execute();

    void undo();

    /** One line for the action history, e.g. "Event 'Iftar' changed from Planned to Open". */
    String description();

    /** False for actions that cannot be taken back, such as messages already sent. */
    default boolean isUndoable() {
        return true;
    }
}
