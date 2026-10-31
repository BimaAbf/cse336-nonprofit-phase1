package nonprofit.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import nonprofit.core.Money;
import nonprofit.model.Donation;
import nonprofit.model.Event;
import nonprofit.patterns.observer.DashboardCounters;
import nonprofit.repository.DataStore;

/** Numbers shown on the dashboard page. */
public class DashboardService {

    private DataStore store;
    private DashboardCounters counters;

    public DashboardService(DataStore store, DashboardCounters counters) {
        this.store = store;
        this.counters = counters;
    }

    public int donorCount() {
        return store.donors.all().size();
    }

    public BigDecimal totalReceived() {
        return total("Received");
    }

    public BigDecimal totalPledged() {
        return total("Pledged");
    }

    public int upcomingEvents() {
        int n = 0;
        for (Event e : store.events.all()) {
            boolean future = e.date != null && !e.date.isBefore(LocalDate.now());
            if (future && !e.status.equals("Cancelled")) {
                n++;
            }
        }
        return n;
    }

    public int volunteerCount() {
        return store.volunteers.all().size();
    }

    public int count(String eventType) {
        return counters.count(eventType);
    }

    private BigDecimal total(String status) {
        BigDecimal sum = Money.ZERO;
        for (Donation d : store.donations.all()) {
            if (d.status.equals(status)) {
                sum = sum.add(d.amount);
            }
        }
        return sum;
    }
}
