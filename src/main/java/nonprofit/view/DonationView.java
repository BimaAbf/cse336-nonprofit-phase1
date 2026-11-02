package nonprofit.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import nonprofit.core.Money;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.LookupItem;
import nonprofit.repository.DataStore;

/** HTML for the donation pages. */
public class DonationView {
    public static String list(List<Donation> items, DataStore store) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < items.size(); i++) {
            Donation d = items.get(i);
            String act = Html.link("/donations/receipt?id=" + d.id, "Receipt");
            if (d.status.equals("Pledged")) {
                act += " " + Html.button("/donations/received", Html.hidden("id", d.id), "Mark received");
            }
            rows.add(new String[] {d.receiptNo, store.donors.get(d.donorId).fullName, Money.format(d.amount), d.status, act});
        }
        String[] heads = {"Receipt", "Donor", "Amount", "Status", ""};
        return Html.link("/donations/new", "New donation") + Html.table(heads, rows);
    }

    public static String form(List<Donor> donors, List<LookupItem> types, List<LookupItem> methods) {
        String[] ids = new String[donors.size()];
        String[] names = new String[donors.size()];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = "" + donors.get(i).id;
            names[i] = donors.get(i).fullName;
        }
        String f = Html.choice("Donor", "donorId", ids, names, "") + Html.input("Amount", "amount", "");
        f += Html.lookup("Type", "donationType", types, "") + Html.lookup("Payment method", "paymentMethod", methods, "");
        f += Html.input("Reference (cheque / appraisal no)", "reference", "") + Html.input("Benefit value", "benefitValue", "0");
        f += Html.input("Date (yyyy-mm-dd)", "date", LocalDate.now().toString());
        return Html.form("/donations/save", f);
    }

    public static String receipt(Donation d, Donor donor, BigDecimal deductible) {
        return "<p>Receipt " + Html.esc(d.receiptNo) + " dated " + d.date + "</p><p>Received from "
                + Html.esc(donor.fullName) + ": " + Money.format(d.amount) + " (" + Html.esc(d.status) + ")</p>"
                + "<p>Tax deductible: " + Money.format(deductible) + "</p>";
    }
}
