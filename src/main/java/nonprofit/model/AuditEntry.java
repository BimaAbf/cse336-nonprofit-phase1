package nonprofit.model;

import java.time.LocalDateTime;

/** One line of the audit log, written by the AuditLogObserver for every domain event. */
public class AuditEntry extends Entity {

    private static final long serialVersionUID = 1L;

    private final LocalDateTime at;
    private final String action;
    private final String details;

    public AuditEntry(LocalDateTime at, String action, String details) {
        this.at = at.withNano(0);
        this.action = action;
        this.details = details;
    }

    public LocalDateTime getAt() { return at; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
}
