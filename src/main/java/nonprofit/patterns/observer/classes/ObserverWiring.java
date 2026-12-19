package nonprofit.patterns.observer.classes;

import nonprofit.model.repository.DataStore;
import nonprofit.model.service.CommunicationService;
import nonprofit.patterns.observer.interfaces.DomainEvent;

/**
 * The one place that decides who listens to what. Services publish events without knowing any of
 * these observers; to add a reaction, write an Observer and subscribe it here.
 */
public final class ObserverWiring {

    private ObserverWiring() {
    }

    /** Subscribe every observer; returns the counters shown on the dashboard. */
    public static DashboardCounters wire(EventBus bus, DataStore store, CommunicationService communication) {
        DashboardCounters counters = new DashboardCounters();
        bus.subscribe(DomainEvent.class, new AuditLogObserver(store.audit()));
        bus.subscribe(DomainEvent.class, counters);
        bus.subscribe(Events.DonationReceived.class, new Notifiers.DonorThankYouNotifier(store, communication));
        bus.subscribe(Events.AttendeeRegistered.class, new Notifiers.TicketConfirmationNotifier(store, communication));
        bus.subscribe(Events.EventUpdated.class, new Notifiers.EventChangeNotifier(store, communication));
        bus.subscribe(Events.VolunteerAssigned.class, new Notifiers.VolunteerAssignmentNotifier(store, communication));
        bus.subscribe(Events.DistributionRecorded.class, new Notifiers.DistributionNotifier(store, communication));
        return counters;
    }
}
