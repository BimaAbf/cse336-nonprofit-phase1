package nonprofit.patterns.template.classes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Template Method | the product: what DocumentTemplate.generate() builds, step by step.
 * Plain data (texts already formatted), so the view that prints it needs no business logic and
 * one view prints every kind of document.
 */
public final class PrintedDocument {

    /** A label and its value, e.g. "Amount" / "EGP 1,250.00". */
    public record Line(String label, String value) {
    }

    /** A table column; numeric columns are right-aligned. */
    public record Column(String name, boolean numeric) {
    }

    private final String kind;
    private final String number;
    private final String title;
    private LocalDate issuedOn = LocalDate.now();
    private final List<String> letterhead = new ArrayList<>();
    private String letterheadArabic = "";
    private String recipientLabel = "";
    private final List<String> recipient = new ArrayList<>();
    private final List<String> paragraphs = new ArrayList<>();
    private final List<Line> facts = new ArrayList<>();
    private final List<Column> columns = new ArrayList<>();
    private final List<List<String>> rows = new ArrayList<>();
    private String emptyTableText = "";
    private final List<Line> totals = new ArrayList<>();
    private String closing = "";
    private final List<String> notes = new ArrayList<>();
    private String signatory = "";
    private String footer = "";

    public PrintedDocument(String kind, String number, String title) {
        this.kind = kind;
        this.number = number;
        this.title = title;
    }

    // ---------------------------------------------------------------- filled by the template steps
    public void issuedOn(LocalDate date) { this.issuedOn = date; }
    public void letterhead(List<String> lines, String arabicName) {
        letterhead.addAll(lines);
        letterheadArabic = arabicName;
    }
    public void signedBy(String signatory) { this.signatory = signatory; }
    public void footer(String footer) { this.footer = footer; }
    public void closing(String closing) { this.closing = closing; }
    public void notes(List<String> notes) { this.notes.addAll(notes); }

    /** Used by the subclasses' primitive operations. */
    public void addressedTo(String label, List<String> lines) {
        recipientLabel = label;
        recipient.addAll(lines.stream().filter(l -> l != null && !l.isBlank()).toList());
    }

    public void paragraph(String text) { paragraphs.add(text); }
    public void fact(String label, String value) { facts.add(new Line(label, value)); }

    public void table(List<Column> columns, String emptyText) {
        this.columns.addAll(columns);
        this.emptyTableText = emptyText;
    }

    public void row(String... cells) { rows.add(List.of(cells)); }
    public void total(String label, String value) { totals.add(new Line(label, value)); }

    // ---------------------------------------------------------------- read by the view
    public String kind() { return kind; }
    public String number() { return number; }
    public String title() { return title; }
    public LocalDate issuedOn() { return issuedOn; }
    public List<String> letterhead() { return List.copyOf(letterhead); }
    public String letterheadArabic() { return letterheadArabic; }
    public String recipientLabel() { return recipientLabel; }
    public List<String> recipient() { return List.copyOf(recipient); }
    public List<String> paragraphs() { return List.copyOf(paragraphs); }
    public List<Line> facts() { return List.copyOf(facts); }
    public List<Column> columns() { return List.copyOf(columns); }
    public List<List<String>> rows() { return List.copyOf(rows); }
    public String emptyTableText() { return emptyTableText; }
    public List<Line> totals() { return List.copyOf(totals); }
    public String closing() { return closing; }
    public List<String> notes() { return List.copyOf(notes); }
    public boolean isSigned() { return !signatory.isBlank(); }
    public String signatory() { return signatory; }
    public String footer() { return footer; }
}
