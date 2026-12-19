package nonprofit.view;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import nonprofit.core.Money;
import nonprofit.patterns.singleton.Configuration;

/** Small helpers shared by the views. Every piece of user data goes through esc(). */
public final class Html {

    private Html() {
    }

    public static String esc(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    public static String money(BigDecimal amount) {
        return esc(Money.format(amount, Configuration.getInstance().currency()));
    }

    public static String url(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    public static String badge(String status) {
        return "<span class=\"badge " + esc(status.split(":")[0].replace(" ", "")) + "\">" + esc(status) + "</span>";
    }

    public static String yesNo(boolean value) {
        return "<span class=\"badge " + (value ? "yes" : "no") + "\">" + (value ? "Yes" : "No") + "</span>";
    }

    /** A button that posts a form (used for actions that change data). */
    public static String postButton(String action, String label, String cssClass, String confirm) {
        String onSubmit = confirm.isEmpty() ? "" : " onsubmit=\"return confirm('" + esc(confirm) + "')\"";
        return "<form class=\"inline-form\" method=\"post\" action=\"" + esc(action) + "\"" + onSubmit
                + "><button class=\"" + cssClass + "\">" + esc(label) + "</button></form>";
    }

    public static String options(Map<String, String> choices, String selected) {
        return choices.entrySet().stream().map(e -> "<option value=\"" + esc(e.getKey()) + "\""
                + (e.getKey().equals(selected) ? " selected" : "") + ">" + esc(e.getValue()) + "</option>")
                .collect(Collectors.joining());
    }

    public static <T> String rows(Collection<T> items, Function<T, String> row, int columns, String empty) {
        if (items.isEmpty()) {
            return "<tr><td colspan=\"" + columns + "\" class=\"hint\">" + esc(empty) + "</td></tr>";
        }
        return items.stream().map(row).collect(Collectors.joining("\n"));
    }

    /** A GET form with a search box (q), optional extra filter fields, and a clear link. */
    public static String searchForm(String action, String search, String extraFields) {
        return "<form method=\"get\" action=\"" + esc(action) + "\" class=\"inline-form search\">"
                + "<input type=\"search\" name=\"q\" value=\"" + esc(search) + "\" placeholder=\"Search\" aria-label=\"Search\"> "
                + extraFields + " <button class=\"secondary\">Filter</button> <a href=\"" + esc(action) + "\">Clear</a></form>";
    }

    public static String patternNote(String html) {
        return "<p class=\"pattern-note\">" + html + "</p>";
    }
}
