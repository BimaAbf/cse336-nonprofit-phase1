package nonprofit.view;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import nonprofit.core.Money;
import nonprofit.model.Donation;
import nonprofit.model.Donor;

/** HTML for the donor pages. */
public class DonorView {
    public static String list(List<Donor> donors) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < donors.size(); i++) {
            Donor d = donors.get(i);
            rows.add(new String[] {d.fullName, d.donorType, d.email, d.phone, Html.actions("/donors", d.id)});
        }
        String[] heads = {"Name", "Type", "Email", "Phone", ""};
        return Html.link("/donors/new", "New donor") + Html.table(heads, rows);
    }

    public static String form(Donor d) {
        String[] types = {"individual", "company"};
        String[] langs = {"en", "ar"};
        String f = Html.hidden("id", d.id) + Html.input("Full name", "fullName", d.fullName);
        f += Html.options("Type", "donorType", types, d.donorType) + Html.input("Email", "email", d.email);
        f += Html.input("Phone", "phone", d.phone) + Html.options("Language", "language", langs, d.language);
        f += Html.check("Consent to email", "consentEmail", d.consentEmail);
        f += Html.check("Consent to SMS", "consentSms", d.consentSms);
        return Html.form("/donors/save", f);
    }

    public static String detail(Donor d, List<Donation> list, BigDecimal deductible) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < list.size(); i++) {
            Donation x = list.get(i);
            rows.add(new String[] {x.receiptNo, x.date.toString(), Money.format(x.amount), x.status});
        }
        String[] heads = {"Receipt", "Date", "Amount", "Status"};
        return "<p>" + Html.esc(d.email + " " + d.phone) + "</p>" + Html.table(heads, rows)
                + "<p>Tax deductible total: " + Money.format(deductible) + "</p>";
    }
}
