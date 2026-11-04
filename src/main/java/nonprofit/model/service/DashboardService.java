package nonprofit.model.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import nonprofit.core.Money;
import nonprofit.model.AuditEntry;
import nonprofit.model.Distribution;
import nonprofit.model.Donation;
import nonprofit.model.Event;
import nonprofit.model.VolunteerAssignment;
import nonprofit.model.repository.DataStore;
import nonprofit.patterns.observer.DashboardCounters;

/** Figures for the dashboard: totals from the data plus the live Observer counters. */
public class DashboardService {

    public record Summary(int donors, BigDecimal receivedThisYear, BigDecimal pledged, long activeVolunteers,
                          BigDecimal volunteerHours, List<Event> upcomingEvents, int beneficiaries,
                          BigDecimal aidValue, int messages, List<AuditEntry> recentActivity,
                          DashboardCounters live) {
    }

    private final DataStore store;
    private final DashboardCounters counters;

    public DashboardService(DataStore store, DashboardCounters counters) {
        this.store = store;
        this.counters = counters;
    }

    public Summary summary() {
        int year = LocalDate.now().getYear();
        List<Donation> donations = store.donations().all();
        List<Event> upcoming = store.events().where(e -> (e.getStatus().equals("Planned") || e.isOpen())
                        && e.getStartAt() != null && !e.getStartAt().toLocalDate().isBefore(LocalDate.now()))
                .stream().sorted(Comparator.comparing(Event::getStartAt)).limit(5).toList();
        return new Summary(
                store.donors().count(),
                sum(donations.stream().filter(d -> d.isReceived() && d.getDonationDate().getYear() == year)
                        .map(Donation::getAmount).toList()),
                sum(donations.stream().filter(d -> !d.isReceived()).map(Donation::getAmount).toList()),
                store.volunteers().where(v -> v.isActive()).size(),
                sum(store.assignments().all().stream().map(VolunteerAssignment::getHours).toList()),
                upcoming,
                store.beneficiaries().count(),
                sum(store.distributions().all().stream().map(Distribution::totalValue).toList()),
                store.messages().count(),
                store.audit().all(Comparator.comparing(AuditEntry::getId).reversed()).stream().limit(8).toList(),
                counters);
    }

    private static BigDecimal sum(List<BigDecimal> values) {
        return values.stream().reduce(Money.ZERO, BigDecimal::add);
    }
}
