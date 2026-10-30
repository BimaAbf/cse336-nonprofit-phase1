package nonprofit.patterns.strategy.matching;

import nonprofit.model.Event;
import nonprofit.model.Volunteer;

/** 100 when the volunteer is free on the event weekday, else 0. */
// PATTERN: Strategy | ROLE: ConcreteStrategy
public class AvailabilityMatchStrategy implements MatchingStrategy {
    public int score(Volunteer v, Event e) {
        if (e.date == null) {
            return 0;
        }
        String day = e.date.getDayOfWeek().toString();
        day = day.substring(0, 1) + day.substring(1, 3).toLowerCase();
        if (v.availability.contains(day)) {
            return 100;
        }
        return 0;
    }

    public String name() {
        return "Availability";
    }
}
