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
}
