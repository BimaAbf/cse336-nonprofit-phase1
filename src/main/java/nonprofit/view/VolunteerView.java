package nonprofit.view;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import nonprofit.model.Assignment;
import nonprofit.model.Volunteer;
import nonprofit.repository.DataStore;

/** HTML for the volunteer pages. */
public class VolunteerView {
    public static String list(List<Volunteer> items) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < items.size(); i++) {
            Volunteer v = items.get(i);
            rows.add(new String[] {v.fullName, v.skills, v.availability, Html.actions("/volunteers", v.id)});
        }
        String[] heads = {"Name", "Skills", "Availability", ""};
        return Html.link("/volunteers/new", "New volunteer") + Html.table(heads, rows);
    }

    public static String form(Volunteer v) {
        String[] langs = {"en", "ar"};
        String f = Html.hidden("id", v.id) + Html.input("Full name", "fullName", v.fullName);
        f += Html.input("Email", "email", v.email) + Html.input("Phone", "phone", v.phone);
        f += Html.input("Skills (codes, comma separated)", "skills", v.skills);
        f += Html.input("Availability (e.g. Fri,Sat)", "availability", v.availability);
        f += Html.options("Language", "language", langs, v.language);
        f += Html.check("Consent to email", "consentEmail", v.consentEmail);
        f += Html.check("Consent to SMS", "consentSms", v.consentSms);
        return Html.form("/volunteers/save", f);
    }

    public static String detail(Volunteer v, List<Assignment> list, BigDecimal total, DataStore store) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < list.size(); i++) {
            Assignment a = list.get(i);
            rows.add(new String[] {store.events.get(a.eventId).title, a.matchStrategy, "" + a.score, a.hours.toString()});
        }
        String[] heads = {"Event", "Strategy", "Score", "Hours"};
        return "<p>" + Html.esc(v.email + " " + v.phone) + "</p>" + Html.table(heads, rows)
                + "<p>Total hours: " + total + "</p>";
    }
}
