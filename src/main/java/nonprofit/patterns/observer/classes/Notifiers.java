package nonprofit.patterns.observer.classes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nonprofit.core.Money;
import nonprofit.model.Distribution;
import nonprofit.model.Donor;
import nonprofit.model.Event;
import nonprofit.model.EventRegistration;
import nonprofit.model.Recipient;
import nonprofit.model.Volunteer;
import nonprofit.model.repository.DataStore;
import nonprofit.model.service.CommunicationService;
import nonprofit.patterns.observer.interfaces.DomainEvent;
import nonprofit.patterns.observer.interfaces.Observer;
import nonprofit.patterns.singleton.classes.Configuration;

/**
 * PATTERN: Observer | ROLE: ConcreteObservers that contact people. Each one listens to a single
 * event type and sends a standard message through the CommunicationService.
 */
public final class Notifiers {

    private Notifiers() {
    }

    /** Base for the notifiers: gives access to the data and the communication service. */
    abstract static class Notifier implements Observer {
        protected final DataStore store;
        protected final CommunicationService communication;

        Notifier(DataStore store, CommunicationService communication) {
            this.store = store;
            this.communication = communication;
        }
    }

    /** DonationReceived -> thank-you message to the donor. */
    public static class DonorThankYouNotifier extends Notifier {
        public DonorThankYouNotifier(DataStore store, CommunicationService communication) {
            super(store, communication);
        }

        @Override
        public void update(DomainEvent event) {
            Events.DonationReceived received = (Events.DonationReceived) event;
            Donor donor = store.donors().get(received.donorId());
            communication.sendTemplate(Recipient.of(donor), "thank_you", false, Map.of(
                    "name", donor.getFullName(),
                    "amount", Money.format(received.amount(), Configuration.getInstance().currency())));
        }
    }

    /** AttendeeRegistered -> ticket confirmation. */
    public static class TicketConfirmationNotifier extends Notifier {
        public TicketConfirmationNotifier(DataStore store, CommunicationService communication) {
            super(store, communication);
        }

        @Override
        public void update(DomainEvent event) {
            Events.AttendeeRegistered registered = (Events.AttendeeRegistered) event;
            EventRegistration registration = store.registrations().get(registered.registrationId());
            Event meeting = store.events().get(registered.eventId());
            communication.sendTemplate(Recipient.of(registration), "ticket_confirmation", false, Map.of(
                    "name", registration.getAttendeeName(), "event", meeting.getTitle(),
                    "date", meeting.startText(), "ticket", registration.getTicketCode()));
        }
    }

    /** EventUpdated -> tell every attendee and assigned volunteer (urgent: fast channel). */
    public static class EventChangeNotifier extends Notifier {
        public EventChangeNotifier(DataStore store, CommunicationService communication) {
            super(store, communication);
        }

        @Override
        public void update(DomainEvent event) {
            Events.EventUpdated updated = (Events.EventUpdated) event;
            String changes = updated.changes().stream().map(c -> c.field() + " is now " + c.after())
                    .collect(Collectors.joining(", "));
            List<Recipient> recipients = new ArrayList<>();
            store.registrations().where(r -> r.getEventId() == updated.eventId())
                    .forEach(r -> recipients.add(Recipient.of(r)));
            store.assignments().where(a -> a.getEventId() == updated.eventId())
                    .forEach(a -> recipients.add(Recipient.of(store.volunteers().get(a.getVolunteerId()))));
            for (Recipient recipient : recipients) {
                communication.sendTemplate(recipient, "event_update", true, Map.of(
                        "name", recipient.name(), "event", updated.title(), "changes", changes));
            }
        }
    }

    /** VolunteerAssigned -> tell the volunteer where and when. */
    public static class VolunteerAssignmentNotifier extends Notifier {
        public VolunteerAssignmentNotifier(DataStore store, CommunicationService communication) {
            super(store, communication);
        }

        @Override
        public void update(DomainEvent event) {
            Events.VolunteerAssigned assigned = (Events.VolunteerAssigned) event;
            Volunteer volunteer = store.volunteers().get(assigned.volunteerId());
            Event meeting = store.events().get(assigned.eventId());
            communication.sendTemplate(Recipient.of(volunteer), "assignment", false, Map.of(
                    "name", volunteer.getFullName(), "event", meeting.getTitle(),
                    "date", meeting.startText()));
        }
    }

    /** DistributionRecorded -> confirmation SMS to the beneficiary. */
    public static class DistributionNotifier extends Notifier {
        public DistributionNotifier(DataStore store, CommunicationService communication) {
            super(store, communication);
        }

        @Override
        public void update(DomainEvent event) {
            Events.DistributionRecorded recorded = (Events.DistributionRecorded) event;
            Distribution distribution = store.distributions().get(recorded.distributionId());
            var beneficiary = store.beneficiaries().get(recorded.beneficiaryId());
            communication.sendTemplate(Recipient.of(beneficiary), "distribution", false, Map.of(
                    "name", beneficiary.getFullName(), "item", distribution.getItem(),
                    "quantity", String.valueOf(distribution.getQuantity())));
        }
    }
}
