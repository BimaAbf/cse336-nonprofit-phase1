package nonprofit.view;

import java.util.List;
import nonprofit.model.LookupItem;

/** Small helpers that build HTML strings. */
public class Html {
    public static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    /** Cells that start with "<" are already HTML; all other cells are escaped. */
    public static String table(String[] heads, List<String[]> rows) {
        StringBuilder sb = new StringBuilder("<table><tr>");
        for (int i = 0; i < heads.length; i++) {
            sb.append("<th>").append(esc(heads[i])).append("</th>");
        }
        sb.append("</tr>");
        for (int r = 0; r < rows.size(); r++) {
            sb.append("<tr>");
            String[] row = rows.get(r);
            for (int c = 0; c < row.length; c++) {
                boolean raw = row[c].startsWith("<");
                sb.append("<td>").append(raw ? row[c] : esc(row[c])).append("</td>");
            }
            sb.append("</tr>");
        }
        return sb.append("</table>").toString();
    }

    public static String link(String href, String text) {
        return "<a href=\"" + href + "\">" + esc(text) + "</a>";
    }

    public static String input(String label, String name, String value) {
        return "<p><label>" + esc(label) + " <input name=\"" + name + "\" value=\"" + esc(value) + "\"></label></p>";
    }

    public static String check(String label, String name, boolean on) {
        String checked = "";
        if (on) {
            checked = " checked";
        }
        return "<p><label><input type=\"checkbox\" name=\"" + name + "\"" + checked + "> " + esc(label) + "</label></p>";
    }

    public static String choice(String label, String name, String[] values, String[] names, String selected) {
        StringBuilder sb = new StringBuilder("<p><label>" + esc(label) + " <select name=\"" + name + "\">");
        for (int i = 0; i < values.length; i++) {
            String sel = "";
            if (values[i].equals(selected)) {
                sel = " selected";
            }
            sb.append("<option value=\"" + esc(values[i]) + "\"" + sel + ">" + esc(names[i]) + "</option>");
        }
        return sb.append("</select></label></p>").toString();
    }

    public static String options(String label, String name, String[] values, String selected) {
        return choice(label, name, values, values, selected);
    }

    public static String lookup(String label, String name, List<LookupItem> items, String selected) {
        String[] codes = new String[items.size()];
        String[] names = new String[items.size()];
        for (int i = 0; i < codes.length; i++) {
            codes[i] = items.get(i).code;
            names[i] = items.get(i).name;
        }
        return choice(label, name, codes, names, selected);
    }

    public static String form(String action, String inner) {
        return "<form method=\"post\" action=\"" + action + "\">" + inner + "<button>Save</button></form>";
    }

    /** A one-button POST form that sends id (and optional extra hidden fields). */
    public static String button(String action, String hidden, String label) {
        return "<form class=\"inline\" method=\"post\" action=\"" + action + "\">" + hidden
                + "<button>" + esc(label) + "</button></form>";
    }

    public static String hidden(String name, long value) {
        return "<input type=\"hidden\" name=\"" + name + "\" value=\"" + value + "\">";
    }

    public static String actions(String base, long id) {
        return link(base + "/view?id=" + id, "View") + " " + link(base + "/edit?id=" + id, "Edit") + " "
                + button(base + "/delete", hidden("id", id), "Delete");
    }
}
