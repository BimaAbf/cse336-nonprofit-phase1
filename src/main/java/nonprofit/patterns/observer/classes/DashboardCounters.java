package nonprofit.patterns.observer.classes;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

import nonprofit.core.Money;
import nonprofit.patterns.observer.interfaces.DomainEvent;
import nonprofit.patterns.observer.interfaces.Observer;

/**
 * PATTERN: Observer | ROLE: ConcreteObserver - live activity counters shown on the dashboard
 * (counted since the server started).
 */
public class DashboardCounters implements Observer {

    private final Map<String, Integer> counts = new TreeMap<>();
    private BigDecimal amountReceived = Money.ZERO;

    @Override
    public synchronized void update(DomainEvent event) {
        counts.merge(event.name(), 1, Integer::sum);
        if (event instanceof Events.DonationReceived received) {
            amountReceived = amountReceived.add(received.amount());
        }
    }

    public synchronized Map<String, Integer> counts() {
        return new TreeMap<>(counts);
    }

    public synchronized BigDecimal amountReceived() {
        return amountReceived;
    }
}
