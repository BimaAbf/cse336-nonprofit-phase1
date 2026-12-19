package nonprofit.view;

import java.util.List;
import java.util.stream.Collectors;

import nonprofit.patterns.template.classes.PrintedDocument.Column;
import nonprofit.patterns.template.classes.PrintedDocument;

import static nonprofit.view.Html.esc;

/**
 * Prints any PrintedDocument. Because every document is produced by the same template method,
 * one view is enough for receipts, statements, certificates and reports.
 */
public final class DocumentView {

    private DocumentView() {
    }

    public static String render(PrintedDocument d, String backHref) {
        List<String> head = d.letterhead();
        String letterhead = "<header><div><h1>" + esc(head.get(0)) + "</h1><div class=\"small\">"
                + head.subList(1, head.size()).stream().map(Html::esc).collect(Collectors.joining("<br>"))
                + "</div></div><div class=\"ar\" dir=\"rtl\">" + esc(d.letterheadArabic()) + "</div></header>";
        String recipient = d.recipient().isEmpty() ? "" : "<div class=\"to\"><div class=\"label\">"
                + esc(d.recipientLabel()) + "</div><strong>" + esc(d.recipient().get(0)) + "</strong>"
                + d.recipient().subList(1, d.recipient().size()).stream().map(l -> "<br>" + esc(l))
                .collect(Collectors.joining()) + "</div>";
        String paragraphs = d.paragraphs().stream().map(p -> "<p>" + esc(p) + "</p>").collect(Collectors.joining());
        String facts = d.facts().isEmpty() ? "" : "<table>" + d.facts().stream()
                .map(f -> "<tr><th>" + esc(f.label()) + "</th><td>" + esc(f.value()) + "</td></tr>")
                .collect(Collectors.joining()) + "</table>";
        String totals = d.totals().isEmpty() ? "" : "<table class=\"totals\">" + d.totals().stream()
                .map(t -> "<tr class=\"total\"><td>" + esc(t.label()) + "</td><td class=\"num\">" + esc(t.value())
                        + "</td></tr>").collect(Collectors.joining()) + "</table>";
        String closing = d.closing().isBlank() ? "" : "<p class=\"closing\">" + esc(d.closing()) + "</p>";
        String notes = d.notes().stream().filter(n -> !n.isBlank()).map(n -> "<p class=\"small\">" + esc(n) + "</p>")
                .collect(Collectors.joining());
        String signature = d.isSigned() ? "<div class=\"signature\">" + esc(d.signatory()) + "</div>" : "";
        return PrintLayout.page(d.title() + " - " + d.number(), backHref, letterhead
                + "<h2>" + esc(d.title()) + "</h2><div class=\"meta\">" + esc(d.kind()) + " no. <strong>"
                + esc(d.number()) + "</strong> - issued " + d.issuedOn() + "</div>"
                + recipient + paragraphs + facts + table(d) + totals + closing + notes + signature
                + "<p class=\"small\" style=\"margin-top:32px\">" + esc(d.footer()) + "</p>");
    }

    private static String table(PrintedDocument d) {
        if (d.columns().isEmpty()) {
            return "";
        }
        List<Column> columns = d.columns();
        String header = columns.stream().map(c -> "<th" + (c.numeric() ? " class=\"num\"" : "") + ">"
                + esc(c.name()) + "</th>").collect(Collectors.joining());
        String rows = d.rows().isEmpty()
                ? "<tr><td colspan=\"" + columns.size() + "\" class=\"small\">" + esc(d.emptyTableText()) + "</td></tr>"
                : d.rows().stream().map(row -> {
                    StringBuilder html = new StringBuilder("<tr>");
                    for (int i = 0; i < row.size(); i++) {
                        html.append("<td").append(columns.get(i).numeric() ? " class=\"num\"" : "").append(">")
                                .append(esc(row.get(i))).append("</td>");
                    }
                    return html.append("</tr>").toString();
                }).collect(Collectors.joining());
        return "<table><tr>" + header + "</tr>" + rows + "</table>";
    }
}
