package nonprofit.patterns.command;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

import nonprofit.core.DomainException;

/**
 * PATTERN: Command | ROLE: Invoker
 * Runs any Command, keeps the action history (newest first, in memory, last 100) and undoes the
 * most recent action that can still be undone. It never looks inside a command: it only calls
 * execute(), undo(), description() and isUndoable().
 */
public class CommandInvoker {

    /** One line of the action history page. */
    public record HistoryEntry(long id, String description, LocalDateTime executedAt, boolean undoable,
                               String status) {
    }

    private static final int LIMIT = 100;

    private static final class Slot {
        private final long id;
        private final Command command;
        private final String description;
        private final LocalDateTime executedAt = LocalDateTime.now().withNano(0);
        private String status = "Done";

        private Slot(long id, Command command) {
            this.id = id;
            this.command = command;
            this.description = command.description();
        }

        private boolean canUndo() {
            return command.isUndoable() && "Done".equals(status);
        }
    }

    private final Deque<Slot> history = new ArrayDeque<>();
    private long nextId = 1;

    /** Execute the command; only a command that succeeded is added to the history. */
    public synchronized <C extends Command> C run(C command) {
        command.execute();
        history.addFirst(new Slot(nextId++, command));
        while (history.size() > LIMIT) {
            history.removeLast();
        }
        return command;
    }

    /** What "Undo" would take back now, if anything. */
    public synchronized Optional<String> nextUndo() {
        return history.stream().filter(Slot::canUndo).findFirst().map(slot -> slot.description);
    }

    /** Undo the most recent action that can be undone and return its description. */
    public synchronized String undoLast() {
        Slot slot = history.stream().filter(Slot::canUndo).findFirst()
                .orElseThrow(() -> new DomainException("There is nothing to undo."));
        try {
            slot.command.undo();
        } catch (RuntimeException e) {
            slot.status = "Undo failed";
            throw new DomainException("Could not undo \"" + slot.description + "\": " + e.getMessage()
                    + " It was removed from the undo list.");
        }
        slot.status = "Undone";
        return slot.description;
    }

    public synchronized List<HistoryEntry> history() {
        return history.stream().map(s -> new HistoryEntry(s.id, s.description, s.executedAt,
                s.command.isUndoable(), s.status)).toList();
    }
}
