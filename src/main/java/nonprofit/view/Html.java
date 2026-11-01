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
}
