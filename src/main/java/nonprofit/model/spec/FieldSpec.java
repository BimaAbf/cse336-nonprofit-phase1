package nonprofit.model.spec;

import java.util.Map;

import nonprofit.model.repository.LookupTable;

/**
 * Describes one form field. The generic CRUD view draws the right input from this, and the
 * generic controller converts the posted text with Editable.set().
 */
public record FieldSpec(String name, String label, Kind kind, boolean required,
                        LookupTable lookup, boolean storesCode, Map<String, String> choices) {

    /** READONLY: shown on the form but never posted (e.g. an event's state, changed by actions). */
    public enum Kind { TEXT, EMAIL, TEXTAREA, NUMBER, MONEY, DATETIME, SELECT, MULTI, DAYS, CHECKBOX, READONLY }

    public static FieldSpec text(String name, String label, boolean required) {
        return new FieldSpec(name, label, Kind.TEXT, required, null, false, Map.of());
    }

    public static FieldSpec of(String name, String label, Kind kind) {
        return new FieldSpec(name, label, kind, false, null, false, Map.of());
    }

    public static FieldSpec choice(String name, String label, Map<String, String> choices) {
        return new FieldSpec(name, label, Kind.SELECT, false, null, false, choices);
    }

    /** A select or multi-select filled from a look-up table (stores the row id). */
    public static FieldSpec lookup(String name, String label, Kind kind, boolean required, LookupTable table) {
        return new FieldSpec(name, label, kind, required, table, false, Map.of());
    }

    /** A select filled from a look-up table that stores the row code (e.g. a channel code). */
    public static FieldSpec lookupCode(String name, String label, LookupTable table) {
        return new FieldSpec(name, label, Kind.SELECT, false, table, true, Map.of());
    }

    /** A field shown with its label but changed elsewhere, never by the form. */
    public static FieldSpec readOnly(String name, String label, Map<String, String> choices) {
        return new FieldSpec(name, label, Kind.READONLY, false, null, false, choices);
    }

    public boolean multiValued() {
        return kind == Kind.MULTI || kind == Kind.DAYS;
    }
}
