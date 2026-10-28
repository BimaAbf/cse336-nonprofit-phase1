package nonprofit.model;

import java.time.LocalDateTime;

/** One line of the audit trail. */
public class AuditEntry extends Entity {
    public String text = "";
    public LocalDateTime time = LocalDateTime.now();
}
