package nonprofit.patterns.observer;

import java.util.HashMap;
import java.util.Map;

/** Counts events by type for the dashboard. */
// PATTERN: Observer | ROLE: ConcreteObserver
public class DashboardCounters implements Observer {
    private Map<String, Integer> counts = new HashMap<String, Integer>();

    public void update(DomainEvent e) {
        counts.put(e.type, Integer.valueOf(count(e.type) + 1));
    }

    public int count(String type) {
        Integer n = counts.get(type);
        if (n == null) {
            return 0;
        }
        return n.intValue();
    }
}
