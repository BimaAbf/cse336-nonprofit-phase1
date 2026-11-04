package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nonprofit.controller.Request;
import nonprofit.model.LookupItem;
import nonprofit.model.repository.LookupTable;

/** Admin pages for the look-up tables: index, list of one table, add/edit form. */
public final class LookupViews {

    private LookupViews() {
    }

    public static String index(Request request, Map<LookupTable, Integer> counts) {
        String rows = counts.entrySet().stream().map(e -> "<tr><td><a href=\"/admin/lookups/" + e.getKey().key() + "\">"
                + esc(e.getKey().title()) + "</a></td><td class=\"hint\">" + esc(e.getKey().purpose())
                + "</td><td class=\"num\">" + e.getValue() + "</td></tr>").collect(Collectors.joining());
        return Layout.page(request, "Look-up tables", """
                <h1>Look-up tables</h1>
                <p class="subtitle">Reference lists used by the forms. Admins add, rename, re-order or deactivate entries here without touching code.</p>
                <div class="table-wrap"><table><tr><th>Table</th><th>Purpose</th><th class="num">Entries</th></tr>%s</table></div>
                """.formatted(rows));
    }

    public static String list(Request request, LookupTable table, List<LookupItem> items) {
        String extraHeader = table.hasExtra() ? "<th>" + esc(table.extraLabel()) + "</th>" : "";
        String rows = Html.rows(items, i -> "<tr><td>" + i.getSortOrder() + "</td><td><code>" + esc(i.getCode())
                + "</code></td><td>" + esc(i.getName()) + "</td><td dir=\"rtl\">" + esc(i.getNameAr()) + "</td>"
                + (table.hasExtra() ? "<td>" + esc(i.getExtra()) + "</td>" : "") + "<td>" + Html.yesNo(i.isActive())
                + "</td><td style=\"white-space:nowrap\"><a class=\"btn small secondary\" href=\"/admin/lookups/" + table.key()
                + "/" + i.getId() + "/edit\">Edit</a> " + Html.postButton("/admin/lookups/" + table.key() + "/" + i.getId()
                + "/delete", "Delete", "small danger", "Delete this entry?") + "</td></tr>", 7, "No entries.");
        return Layout.page(request, table.title(), """
                <h1>%s</h1>
                <p class="subtitle"><a href="/admin/lookups">All look-up tables</a> - %s</p>
                <div class="toolbar"><a class="btn" href="/admin/lookups/%s/new">New entry</a></div>
                <div class="table-wrap"><table>
                <tr><th>Order</th><th>Code</th><th>Name</th><th>Arabic name</th>%s<th>Active</th><th></th></tr>
                %s</table></div>
                <p class="hint">An entry that is already used by a record cannot be deleted; deactivate it instead.</p>
                """.formatted(esc(table.title()), esc(table.purpose()), table.key(), extraHeader, rows));
    }

    public static String form(Request request, LookupTable table, LookupItem item, List<String> errors) {
        String errorList = errors.stream().map(e -> "<div class=\"flash error\">" + esc(e) + "</div>")
                .collect(Collectors.joining());
        String extra = !table.hasExtra() ? "" : "<label for=\"extra\">" + esc(table.extraLabel()) + " *</label>"
                + "<select id=\"extra\" name=\"extra\">" + Html.options(table.extraChoices(), item.getExtra()) + "</select>";
        String action = item.getId() == 0 ? "/admin/lookups/" + table.key() + "/new"
                : "/admin/lookups/" + table.key() + "/" + item.getId() + "/edit";
        String title = item.getId() == 0 ? "New entry" : "Edit " + item.getName();
        return Layout.page(request, title, """
                <h1>%s</h1>
                <p class="subtitle"><a href="/admin/lookups/%s">Back to %s</a></p>
                %s
                <div class="panel"><form method="post" action="%s" class="stacked">
                  <label for="code">Code * <span class="hint">lower-case, digits, underscore</span></label>
                  <input id="code" type="text" name="code" value="%s" required>
                  <label for="name">Name *</label><input id="name" type="text" name="name" value="%s" required>
                  <label for="name_ar">Arabic name</label><input id="name_ar" type="text" name="name_ar" value="%s" dir="rtl">
                  <label for="sort_order">Sort order</label><input id="sort_order" type="number" name="sort_order" value="%d">
                  %s
                  <div class="check-row"><label class="inline"><input type="checkbox" name="active"%s> Active</label></div>
                  <p style="margin-top:18px"><button type="submit">Save</button></p>
                </form></div>
                """.formatted(esc(title), table.key(), esc(table.title().toLowerCase()), errorList, action,
                esc(item.getCode()), esc(item.getName()), esc(item.getNameAr()), item.getSortOrder(), extra,
                item.isActive() ? " checked" : ""));
    }
}
