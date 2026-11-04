package nonprofit.model;

/**
 * Lets the generic CRUD controller and views read and write an entity field by name, so one
 * controller and two views serve donors, volunteers, events and beneficiaries.
 */
public interface Editable {

    /** Text shown in a form field or a list cell (ids for references, "true"/"false" for flags). */
    String get(String field);

    /** Parse and store the posted value; throws IllegalArgumentException for bad input. */
    void set(String field, String value);

    /** Name shown in lists, the audit log and messages. */
    String label();
}
