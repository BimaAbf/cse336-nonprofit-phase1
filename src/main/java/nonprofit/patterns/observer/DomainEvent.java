package nonprofit.patterns.observer;

import java.math.BigDecimal;
import nonprofit.core.Money;

/** Something that happened in the system. */
public class DomainEvent {
    public static final String DONATION = "donation";
    public static final String PLEDGE = "pledge";
    public static final String RECORD = "record";
    public static final String EVENT_CHANGED = "event_changed";

    public String type;
    public String text;
    public long donorId;
    public BigDecimal amount = Money.ZERO;

    public DomainEvent(String type, String text) {
        this.type = type;
        this.text = text;
    }
}
