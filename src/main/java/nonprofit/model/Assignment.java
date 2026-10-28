package nonprofit.model;

import java.math.BigDecimal;
import nonprofit.core.Money;

/** A volunteer placed on an event. */
public class Assignment extends Entity {
    public long volunteerId;
    public long eventId;
    public String matchStrategy = "";
    public int score;
    public BigDecimal hours = Money.ZERO;
}
