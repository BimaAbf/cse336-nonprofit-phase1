package nonprofit.view;

import java.util.ArrayList;
import java.util.List;
import nonprofit.model.LookupItem;
import nonprofit.service.LookupService;

/** HTML for the lookup pages. */
public class LookupView {
    public static String index() {
        StringBuilder sb = new StringBuilder("<ul>");
        for (int i = 0; i < LookupService.TABLES.length; i++) {
            String t = LookupService.TABLES[i];
            sb.append("<li>").append(Html.link("/lookups/table?name=" + t, t)).append("</li>");
        }
        return sb.append("</ul>").toString();
    }

    public static String table(String name, List<LookupItem> items) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = 0; i < items.size(); i++) {
            rows.add(new String[] {items.get(i).code, editForm(name, items.get(i)),
                Html.button("/lookups/delete", Html.hidden("id", items.get(i).id) + hiddenName(name), "Delete")});
        }
        String add = hiddenName(name) + Html.input("Code", "code", "") + Html.input("Name", "label", "")
                + Html.input("Extra", "extra", "");
        return Html.table(new String[] {"Code", "Edit", ""}, rows) + "<h2>Add</h2>" + Html.form("/lookups/add", add);
    }

    private static String hiddenName(String name) {
        return "<input type=\"hidden\" name=\"name\" value=\"" + Html.esc(name) + "\">";
    }

    private static String editForm(String name, LookupItem i) {
        String checked = "";
        if (i.active) {
            checked = " checked";
        }
        return "<form method=\"post\" action=\"/lookups/update\">" + Html.hidden("id", i.id) + hiddenName(name)
                + "<input name=\"label\" value=\"" + Html.esc(i.name) + "\"> <input name=\"extra\" value=\""
                + Html.esc(i.extra) + "\"> <input type=\"checkbox\" name=\"active\"" + checked + "> active "
                + "<button>Save</button></form>";
    }
}
