package nonprofit.model;

/** What a signed-in user may do. Roles are sets of permissions (see Role). */
public enum Permission {
    /** See dashboards, donations, events, volunteers, documents. */
    VIEW,
    /** See personal data of beneficiaries and the message log. */
    VIEW_PRIVATE,
    /** Day-to-day work: record, register, assign, check in, send, undo. */
    OPERATE,
    /** Delete records. */
    DELETE,
    /** Look-up tables and user accounts. */
    ADMINISTER
}
