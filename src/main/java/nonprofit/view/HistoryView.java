package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.List;

import nonprofit.controller.Request;
import nonprofit.patterns.command.CommandInvoker.HistoryEntry;

/** The action history: every Command the invoker ran since the application started. */
public final class HistoryView {

    private HistoryView() {
    }

    public static String render(Request request, List<HistoryEntry> entries, String nextUndo) {
        String undo = nextUndo.isEmpty()
                ? "<span class=\"hint\">Nothing to undo.</span>"
                : Html.postButton("/history/undo", "Undo last action", "secondary", "")
                + " <span class=\"hint\">would undo: " + esc(nextUndo) + "</span>";
        String rows = Html.rows(entries, e -> "<tr><td>" + e.id() + "</td><td>" + e.executedAt().toString().replace('T', ' ')
                + "</td><td>" + esc(e.description()) + "</td><td>" + Html.yesNo(e.undoable()) + "</td><td>"
                + Html.badge(e.status()) + "</td></tr>", 5, "No actions yet in this session.");
        return Layout.page(request, "Action history", """
                <h1>Action history</h1>
                <p class="subtitle">Actions taken since the application started (newest first, last 100).</p>
                %s
                <div class="toolbar">%s</div>
                <div class="table-wrap"><table><tr><th>#</th><th>When</th><th>Action</th><th>Undoable</th><th>Status</th></tr>%s</table></div>
                """.formatted(Html.patternNote("Command: each action (event status change, registration, check-in, "
                        + "volunteer assignment, hours, donation received or deleted, aid distribution, reminders) is a "
                        + "<code>Command</code> object with <code>execute()</code> and <code>undo()</code>. The "
                        + "<code>CommandInvoker</code> runs it and keeps this history; Undo calls <code>undo()</code> on "
                        + "the newest action that can be undone. \"Mark everyone present\" is a <code>MacroCommand</code>. "
                        + "Reminders cannot be recalled, so they are not undoable."), undo, rows));
    }
}
