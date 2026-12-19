package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.LinkedHashMap;
import java.util.Map;

import nonprofit.controller.Request;
import nonprofit.patterns.facade.NonProfitFacade.AuditPage;

/** Admin page: the full audit log written by the AuditLogObserver, with filters. */
public final class AuditView {

    private AuditView() {
    }

    public static String render(Request request, AuditPage page, String action, String search) {
        Map<String, String> actions = new LinkedHashMap<>();
        actions.put("", "Any action");
        page.actions().forEach(a -> actions.put(a, a));
        String rows = Html.rows(page.entries(), e -> "<tr><td style=\"white-space:nowrap\">"
                + e.getAt().toString().replace('T', ' ') + "</td><td>" + Html.badge(e.getAction()) + "</td><td>"
                + esc(e.getDetails()) + "</td></tr>", 3, "No matching entries.");
        String shown = page.total() > page.entries().size()
                ? page.entries().size() + " newest of " + page.total() : String.valueOf(page.total());
        return Layout.page(request, "Audit log", """
                <h1>Audit log</h1>
                <p class="subtitle">%s entr%s, newest first.</p>
                %s
                <div class="toolbar">%s</div>
                <div class="table-wrap"><table><tr><th>When</th><th>Action</th><th>Details</th></tr>%s</table></div>
                """.formatted(shown, page.total() == 1 ? "y" : "ies",
                Html.patternNote("Observer: <code>AuditLogObserver</code> subscribes to every domain event on the "
                        + "<code>EventBus</code> and writes one line here, so no module has to remember to log."),
                Html.searchForm("/admin/audit", search, "<select name=\"action\" aria-label=\"Action\">"
                        + Html.options(actions, action) + "</select>"), rows));
    }
}
