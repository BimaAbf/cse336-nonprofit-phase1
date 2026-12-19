package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.List;

import nonprofit.controller.Request;
import nonprofit.model.AuditEntry;

/** Admin page: the audit log written by the AuditLogObserver (newest 300 lines). */
public final class AuditView {

    private AuditView() {
    }

    public static String render(Request request, List<AuditEntry> entries) {
        String rows = Html.rows(entries, e -> "<tr><td style=\"white-space:nowrap\">"
                + e.getAt().toString().replace('T', ' ') + "</td><td>" + Html.badge(e.getAction()) + "</td><td>"
                + esc(e.getDetails()) + "</td></tr>", 3, "No entries yet.");
        return Layout.page(request, "Audit log", """
                <h1>Audit log</h1>
                <p class="subtitle">Newest first.</p>
                %s
                <div class="table-wrap"><table><tr><th>When</th><th>Action</th><th>Details</th></tr>%s</table></div>
                """.formatted(Html.patternNote("Observer: <code>AuditLogObserver</code> subscribes to every domain event on the "
                        + "<code>EventBus</code> and writes one line here, so no module has to remember to log."), rows));
    }
}
