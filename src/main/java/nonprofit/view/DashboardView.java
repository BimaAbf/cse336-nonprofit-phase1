package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.Map;

import nonprofit.controller.Request;
import nonprofit.model.service.DashboardService.Summary;

/** The dashboard: key figures, upcoming events, live Observer counters and the audit log. */
public final class DashboardView {

    private DashboardView() {
    }

    public static String render(Request request, Summary s) {
        String cards = card("Received this year", Html.money(s.receivedThisYear()))
                + card("Pledged, not yet received", Html.money(s.pledged()))
                + card("Donors", String.valueOf(s.donors()))
                + card("Active volunteers", String.valueOf(s.activeVolunteers()))
                + card("Volunteer hours", s.volunteerHours().toPlainString())
                + card("Beneficiaries", String.valueOf(s.beneficiaries()))
                + card("Aid distributed", Html.money(s.aidValue()))
                + card("Messages logged", String.valueOf(s.messages()));
        String events = Html.rows(s.upcomingEvents(), e -> "<tr><td><a href=\"/events/" + e.getId() + "\">"
                + esc(e.getTitle()) + "</a></td><td>" + esc(e.startText()) + "</td><td>"
                + Html.badge(e.getStatus()) + "</td></tr>", 3, "No upcoming events.");
        Map<String, Integer> counts = s.live().counts();
        String live = Html.rows(counts.entrySet(), e -> "<tr><td>" + esc(e.getKey()) + "</td><td class=\"num\">"
                + e.getValue() + "</td></tr>", 2, "Nothing yet: record a donation or register an attendee.");
        String audit = Html.rows(s.recentActivity(), a -> "<tr><td style=\"white-space:nowrap\">"
                + esc(a.getAt().toString().replace('T', ' ')) + "</td><td><strong>" + esc(a.getAction())
                + "</strong><br><span class=\"hint\">" + esc(a.getDetails()) + "</span></td></tr>", 2, "No activity yet.");
        return Layout.page(request, "Dashboard", """
                <h1>Dashboard</h1>
                <p class="subtitle">Overview of donations, volunteers, events and beneficiaries. All data is fictitious.</p>
                <div class="cards">%s</div>
                <div class="grid-2">
                  <div>
                    <h2>Upcoming events</h2>
                    <div class="table-wrap"><table><tr><th>Event</th><th>Starts</th><th>Status</th></tr>%s</table></div>
                    <h2>Live activity since the server started</h2>
                    %s
                    <div class="table-wrap"><table><tr><th>Event</th><th class="num">Count</th></tr>%s
                    <tr><th>Donations received since start</th><th class="num">%s</th></tr></table></div>
                  </div>
                  <div>
                    <h2>Recent activity (audit log)</h2>
                    <div class="table-wrap"><table><tr><th>When</th><th>What</th></tr>%s</table></div>
                  </div>
                </div>
                """.formatted(cards, events,
                Html.patternNote("Observer: these counters are a <code>DashboardCounters</code> observer "
                        + "subscribed to every domain event on the <code>EventBus</code>."),
                live, Html.money(s.live().amountReceived()), audit));
    }

    private static String card(String label, String value) {
        return "<div class=\"card\"><div class=\"label\">" + esc(label) + "</div><div class=\"value\">" + value
                + "</div></div>";
    }
}
