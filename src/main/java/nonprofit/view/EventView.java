package nonprofit.view;

import java.util.ArrayList;
import java.util.List;
import nonprofit.core.Money;
import nonprofit.model.Assignment;
import nonprofit.model.Event;
import nonprofit.model.LookupItem;
import nonprofit.model.Registration;
import nonprofit.patterns.strategy.matching.Match;
import nonprofit.repository.DataStore;

/** HTML for the event pages. */
public class EventView {
    public static String list(List<Event> items) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < items.size(); i++) {
            Event e = items.get(i);
            rows.add(new String[] {e.title, "" + e.date, e.location, e.status, Html.actions("/events", e.id)});
        }
        String[] heads = {"Title", "Date", "Location", "Status", ""};
        return Html.link("/events/new", "New event") + Html.table(heads, rows);
    }

    public static String form(Event e, List<LookupItem> types) {
        String[] states = {"Planned", "Open", "Completed", "Cancelled"};
        String date = "";
        if (e.date != null) {
            date = e.date.toString();
        }
        String f = Html.hidden("id", e.id) + Html.input("Title", "title", e.title);
        f += Html.lookup("Type", "eventType", types, e.eventType) + Html.options("Status", "status", states, e.status);
        f += Html.input("Date (yyyy-mm-dd)", "date", date) + Html.input("Location", "location", e.location);
        f += Html.input("Capacity", "capacity", "" + e.capacity);
        f += Html.input("Required skills (codes)", "requiredSkills", e.requiredSkills);
        f += Html.input("Ticket price", "ticketPrice", e.ticketPrice.toString());
        return Html.form("/events/save", f);
    }

    public static String detail(Event e, List<Registration> regs, List<Assignment> assigned,
            List<Match> matches, String strategy, DataStore store) {
        String id = Html.hidden("id", e.id);
        String reg = Html.input("Name", "name", "") + Html.input("Email", "email", "");
        return "<p>" + Html.esc(e.date + " at " + e.location + ", ticket " + Money.format(e.ticketPrice)) + "</p>"
                + "<h2>Registrations</h2>" + registrations(e, regs)
                + Html.form("/events/register", id + reg)
                + "<h2>Volunteers assigned</h2>" + assignments(e, assigned, store)
                + "<h2>Suggested volunteers</h2>" + suggestions(e, matches, strategy);
    }

    private static String registrations(Event e, List<Registration> regs) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < regs.size(); i++) {
            Registration r = regs.get(i);
            String hidden = Html.hidden("id", e.id) + Html.hidden("reg", r.id);
            String state = "Checked in";
            if (!r.attended) {
                state = Html.button("/events/checkin", hidden, "Check in");
            }
            rows.add(new String[] {r.attendeeName, r.ticketCode, state});
        }
        return Html.table(new String[] {"Attendee", "Ticket", ""}, rows);
    }

    private static String assignments(Event e, List<Assignment> list, DataStore store) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < list.size(); i++) {
            Assignment a = list.get(i);
            String form = "<form class=\"inline\" method=\"post\" action=\"/events/hours\">" + Html.hidden("id", e.id)
                    + Html.hidden("assignment", a.id) + "<input name=\"hours\" size=\"4\"><button>Log hours</button></form>";
            rows.add(new String[] {store.volunteers.get(a.volunteerId).fullName, a.hours.toString(), form});
        }
        return Html.table(new String[] {"Volunteer", "Hours", ""}, rows);
    }

    private static String suggestions(Event e, List<Match> matches, String strategy) {
        String[] codes = {"skills", "availability", "balanced"};
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < matches.size(); i++) {
            Match m = matches.get(i);
            String hidden = Html.hidden("id", e.id) + Html.hidden("volunteer", m.volunteer.id)
                    + "<input type=\"hidden\" name=\"strategy\" value=\"" + strategy + "\">";
            rows.add(new String[] {m.volunteer.fullName, "" + m.score, Html.button("/events/assign", hidden, "Assign")});
        }
        String pick = "<form method=\"get\" action=\"/events/view\">" + Html.hidden("id", e.id)
                + Html.options("Strategy", "strategy", codes, strategy) + "<button>Rank</button></form>";
        return pick + Html.table(new String[] {"Volunteer", "Score", ""}, rows);
    }
}
