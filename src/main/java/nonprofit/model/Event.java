package nonprofit.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import nonprofit.core.Money;

/** A foundation event. */
public class Event extends Entity {
    public String title = "";
    public String eventType = "";
    public String status = "Planned";
    public LocalDate date;
    public String location = "";
    public int capacity = 50;
    public String requiredSkills = "";
    public BigDecimal ticketPrice = Money.ZERO;
}
