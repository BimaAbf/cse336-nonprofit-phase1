package nonprofit.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import nonprofit.core.Money;

/** A volunteer assigned to an event, with the matching strategy used and the hours worked. */
public class VolunteerAssignment extends Entity {

    private static final long serialVersionUID = 1L;

    private final long volunteerId;
    private final long eventId;
    private final String matchStrategy;
    private final BigDecimal matchScore;
    private BigDecimal hours = Money.ZERO;
    private final LocalDateTime assignedAt = LocalDateTime.now().withNano(0);

    public VolunteerAssignment(long volunteerId, long eventId, String matchStrategy, BigDecimal matchScore) {
        this.volunteerId = volunteerId;
        this.eventId = eventId;
        this.matchStrategy = matchStrategy;
        this.matchScore = Money.of(matchScore);
    }

    public long getVolunteerId() { return volunteerId; }
    public long getEventId() { return eventId; }
    public String getMatchStrategy() { return matchStrategy; }
    public BigDecimal getMatchScore() { return matchScore; }
    public BigDecimal getHours() { return hours; }
    public void setHours(BigDecimal hours) { this.hours = Money.of(hours); }
    public LocalDateTime getAssignedAt() { return assignedAt; }
}
