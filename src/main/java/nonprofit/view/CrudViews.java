package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import nonprofit.controller.Request;
import nonprofit.model.Editable;
import nonprofit.model.Entity;
import nonprofit.model.spec.EntitySpec;
import nonprofit.model.spec.FieldSpec;

/**
 * Generic list and form pages for any EntitySpec (donors, volunteers, events, beneficiaries).
 * `choices` holds, per field, the (value -> label) options to show: fixed choices or active
 * look-up rows. `names` holds every look-up row (also inactive) to display stored values.
 */
public final class CrudViews {

    private CrudViews() {
    }

    public static String list(Request request, EntitySpec spec, List<Entity> records,
                              Map<String, Map<String, String>> names, String search) {
        List<FieldSpec> columns = spec.listColumns().stream().map(spec::field).toList();
        String header = columns.stream().map(f -> "<th>" + esc(f.label()) + "</th>").collect(Collectors.joining());
        String rows = Html.rows(records, record -> {
            Editable editable = (Editable) record;
            StringBuilder row = new StringBuilder("<tr>");
            for (int i = 0; i < columns.size(); i++) {
                String value = esc(display(columns.get(i), editable.get(columns.get(i).name()), names));
                row.append("<td>").append(i == 0 ? "<a href=\"" + spec.detailUrl(record.getId()) + "\">"
                        + value + "</a>" : value).append("</td>");
            }
            return row.append("<td><a class=\"btn small secondary\" href=\"/records/").append(spec.key())
                    .append("/").append(record.getId()).append("/edit\">Edit</a></td></tr>").toString();
        }, columns.size() + 1, "No records yet.");
        String extra = switch (spec.key()) {
            case "donors" -> "<a class=\"btn secondary\" href=\"/donations/new\">Record a donation</a>";
            case "beneficiaries" -> "<a class=\"btn secondary\" href=\"/impact\">Impact summary</a>";
            default -> "";
        };
        return Layout.page(request, spec.title(), """
                <h1>%s</h1>
                <p class="subtitle">%d record(s)%s.</p>
                <div class="toolbar"><a class="btn" href="/records/%s/new">New %s</a> %s %s</div>
                <div class="table-wrap"><table>
                <tr>%s<th></th></tr>
                %s
                </table></div>
                """.formatted(esc(spec.title()), records.size(),
                search.isBlank() ? "" : " matching \"" + esc(search) + "\"", spec.key(),
                esc(spec.singular().toLowerCase()), extra, Html.searchForm("/records/" + spec.key(), search, ""), header, rows));
    }

    public static String form(Request request, EntitySpec spec, Entity record, boolean isNew,
                              Map<String, Map<String, String>> choices, List<String> errors) {
        Editable editable = (Editable) record;
        String fields = spec.fields().stream().map(f -> field(f, editable.get(f.name()), choices.get(f.name())))
                .collect(Collectors.joining("\n"));
        String errorList = errors.stream().map(e -> "<div class=\"flash error\">" + esc(e) + "</div>")
                .collect(Collectors.joining());
        String action = isNew ? "/records/" + spec.key() + "/new" : "/records/" + spec.key() + "/" + record.getId() + "/edit";
        String delete = isNew ? "" : Html.postButton("/records/" + spec.key() + "/" + record.getId() + "/delete",
                "Delete " + spec.singular().toLowerCase(), "danger", "Delete this record?");
        String title = (isNew ? "New " : "Edit ") + spec.singular().toLowerCase();
        return Layout.page(request, title, """
                <h1>%s</h1>
                <p class="subtitle"><a href="/records/%s">Back to %s</a></p>
                %s
                <div class="panel"><form method="post" action="%s" class="stacked">
                %s
                <p style="margin-top:18px"><button type="submit">Save</button></p>
                </form></div>
                %s
                """.formatted(esc(title), spec.key(), esc(spec.title().toLowerCase()), errorList, action, fields, delete));
    }

    /** Human-readable value: names instead of ids, Yes/No for flags. */
    static String display(FieldSpec field, String value, Map<String, Map<String, String>> names) {
        Map<String, String> labels = names.getOrDefault(field.name(), field.choices());
        return switch (field.kind()) {
            case CHECKBOX -> Boolean.parseBoolean(value) ? "Yes" : "No";
            case MULTI -> Arrays.stream(value.split(",")).filter(v -> !v.isBlank())
                    .map(v -> labels.getOrDefault(v, v)).collect(Collectors.joining(", "));
            case SELECT, READONLY -> labels.getOrDefault(value, value);
            case DATETIME -> value.replace('T', ' ');
            default -> value;
        };
    }

    private static String field(FieldSpec f, String value, Map<String, String> choices) {
        String label = "<label for=\"" + f.name() + "\">" + esc(f.label()) + (f.required() ? " *" : "") + "</label>";
        String required = f.required() ? " required" : "";
        return switch (f.kind()) {
            case CHECKBOX -> "<div class=\"check-row\"><label class=\"inline\"><input type=\"checkbox\" name=\""
                    + f.name() + "\"" + (Boolean.parseBoolean(value) ? " checked" : "") + "> " + esc(f.label())
                    + "</label></div>";
            case READONLY -> label + "<p class=\"readonly\">" + Html.badge(value) + " <span class=\"hint\">"
                    + esc(choices.getOrDefault(value, value)) + " - changed with the actions on the record's own page."
                    + "</span></p>";
            case TEXTAREA -> label + "<textarea id=\"" + f.name() + "\" name=\"" + f.name() + "\">" + esc(value) + "</textarea>";
            case SELECT -> label + "<select id=\"" + f.name() + "\" name=\"" + f.name() + "\"" + required + ">"
                    + (f.lookup() != null ? "<option value=\"\">-- choose --</option>" : "")
                    + Html.options(choices, value) + "</select>";
            case MULTI, DAYS -> label + checkboxes(f.name(), choices, Set.of(value.split(",")));
            default -> label + "<input id=\"" + f.name() + "\" type=\"" + inputType(f.kind()) + "\" name=\""
                    + f.name() + "\" value=\"" + esc(value) + "\"" + required + ">";
        };
    }

    private static String checkboxes(String name, Map<String, String> choices, Set<String> checked) {
        return "<div class=\"checks\">" + choices.entrySet().stream()
                .map(e -> "<label><input type=\"checkbox\" name=\"" + name + "\" value=\"" + esc(e.getKey()) + "\""
                        + (checked.contains(e.getKey()) ? " checked" : "") + "> " + esc(e.getValue()) + "</label>")
                .collect(Collectors.joining()) + "</div>";
    }

    private static String inputType(FieldSpec.Kind kind) {
        return switch (kind) {
            case EMAIL -> "email";
            case NUMBER -> "number";
            case DATETIME -> "datetime-local";
            default -> "text";
        };
    }
}
