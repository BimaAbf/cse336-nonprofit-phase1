package nonprofit.view;

import nonprofit.core.Money;
import nonprofit.patterns.observer.DomainEvent;
import nonprofit.service.DashboardService;

/** HTML for the dashboard. */
public class DashboardView {
    public static String page(DashboardService d) {
        return "<ul><li>Donors: " + d.donorCount() + "</li><li>Volunteers: " + d.volunteerCount()
                + "</li><li>Upcoming events: " + d.upcomingEvents()
                + "</li><li>Received: " + Money.format(d.totalReceived())
                + "</li><li>Pledged: " + Money.format(d.totalPledged())
                + "</li><li>Donations recorded this session: " + d.count(DomainEvent.DONATION)
                + "</li><li>Pledges this session: " + d.count(DomainEvent.PLEDGE) + "</li></ul>";
    }
}
