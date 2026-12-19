package nonprofit.patterns.command;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Command | ROLE: MacroCommand (Lab 7) - several commands run as one action and undone
 * as one action, in reverse order. Used for "mark everyone present" at an event (one
 * SetAttendanceCommand per attendee). If one step fails, the steps already done are undone
 * so the macro is all-or-nothing.
 */
public class MacroCommand implements Command {

    private final String description;
    private final List<Command> commands;

    public MacroCommand(String description, List<Command> commands) {
        this.description = description;
        this.commands = List.copyOf(commands);
    }

    @Override
    public void execute() {
        List<Command> done = new ArrayList<>();
        try {
            for (Command command : commands) {
                command.execute();
                done.add(command);
            }
        } catch (RuntimeException e) {
            for (int i = done.size() - 1; i >= 0; i--) {
                done.get(i).undo();
            }
            throw e;
        }
    }

    @Override
    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }

    @Override
    public boolean isUndoable() {
        return commands.stream().allMatch(Command::isUndoable);
    }

    @Override
    public String description() {
        return description + " (" + commands.size() + " step" + (commands.size() == 1 ? "" : "s") + ")";
    }

    public int size() {
        return commands.size();
    }
}
