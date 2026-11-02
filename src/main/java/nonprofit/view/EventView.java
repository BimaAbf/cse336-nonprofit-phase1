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
}
