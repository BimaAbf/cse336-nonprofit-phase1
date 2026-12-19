package nonprofit.patterns.strategy.classes;

import java.math.BigDecimal;
import java.util.List;

import nonprofit.core.Money;
import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.patterns.strategy.interfaces.MatchingStrategy;

/** PATTERN: Strategy | ROLE: ConcreteStrategy - 100 if the volunteer is free on the event day. */
public class AvailabilityMatchStrategy implements MatchingStrategy {

    @Override
    public String key() {
        return "availability";
    }

    @Override
    public String label() {
        return "Available on the event day";
    }

    @Override
    public Score score(Volunteer volunteer, Event event) {
        String day = event.weekday();
        if (volunteer.availableDays().contains(day)) {
            return new Score(new BigDecimal("100.00"), List.of("available on " + day));
        }
        return new Score(Money.ZERO, List.of("not available on " + day));
    }
}
