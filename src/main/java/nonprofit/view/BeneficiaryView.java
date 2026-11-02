package nonprofit.view;

import java.util.ArrayList;
import java.util.List;
import nonprofit.core.Money;
import nonprofit.model.Beneficiary;
import nonprofit.model.Distribution;
import nonprofit.model.LookupItem;
import nonprofit.service.ImpactRow;

/** HTML for the beneficiary pages. */
public class BeneficiaryView {
    public static String list(List<Beneficiary> items) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < items.size(); i++) {
            Beneficiary b = items.get(i);
            rows.add(new String[] {b.fullName, b.needCategory, "" + b.householdSize, Html.actions("/beneficiaries", b.id)});
        }
        String[] heads = {"Name", "Need", "Household", ""};
        return Html.link("/beneficiaries/new", "New beneficiary") + " " + Html.link("/beneficiaries/impact", "Impact report")
                + Html.table(heads, rows);
    }

    public static String form(Beneficiary b, List<LookupItem> needs) {
        String[] langs = {"ar", "en"};
        String f = Html.hidden("id", b.id) + Html.input("Full name", "fullName", b.fullName);
        f += Html.input("Phone", "phone", b.phone) + Html.lookup("Need", "needCategory", needs, b.needCategory);
        f += Html.input("Household size", "householdSize", "" + b.householdSize);
        f += Html.options("Language", "language", langs, b.language) + Html.check("Consent to SMS", "consentSms", b.consentSms);
        return Html.form("/beneficiaries/save", f);
    }

    public static String detail(Beneficiary b, List<Distribution> list) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < list.size(); i++) {
            Distribution d = list.get(i);
            rows.add(new String[] {d.item, "" + d.quantity, Money.format(d.unitValue)});
        }
        String f = Html.hidden("id", b.id) + Html.input("Item", "item", "") + Html.input("Quantity", "quantity", "1")
                + Html.input("Unit value", "unitValue", "0");
        return Html.table(new String[] {"Item", "Quantity", "Unit value"}, rows)
                + "<h2>Distribute</h2>" + Html.form("/beneficiaries/distribute", f);
    }

    public static String impact(List<ImpactRow> items) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < items.size(); i++) {
            ImpactRow r = items.get(i);
            rows.add(new String[] {r.need, "" + r.households, "" + r.people, "" + r.distributions, Money.format(r.value)});
        }
        return Html.table(new String[] {"Need", "Households", "People", "Distributions", "Value"}, rows);
    }
}
