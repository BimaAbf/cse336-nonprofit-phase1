package nonprofit;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import nonprofit.model.Donation;
import nonprofit.model.Event;
import nonprofit.model.Message;
import nonprofit.model.repository.LookupTable;
import nonprofit.model.spec.EntitySpecs;
import nonprofit.patterns.observer.classes.EventBus;
import nonprofit.patterns.observer.classes.Events;
import nonprofit.patterns.observer.interfaces.DomainEvent;
import nonprofit.patterns.observer.interfaces.Observer;

/** Observer: the EventBus notifies subscribed observers; services publish, observers react. */
public class ObserverTest extends AppTestCase {

    private static final class Recorder implements Observer {
        final List<DomainEvent> seen = new ArrayList<>();

        public void update(DomainEvent event) {
            seen.add(event);
        }
    }

    public void testSubscriberReceivesOnlyItsEventType() {
        Recorder recorder = new Recorder();
        EventBus.getInstance().subscribe(Events.DonationReceived.class, recorder);
        EventBus.getInstance().publish(new Events.DonationReceived(1, 1, BigDecimal.TEN));
        EventBus.getInstance().publish(new Events.HoursLogged(1, 1, BigDecimal.ONE));
        assertEquals(1, recorder.seen.size());
        assertEquals("DonationReceived", recorder.seen.get(0).name());
    }

    public void testBaseTypeSubscriberReceivesEverythingUntilUnsubscribed() {
        Recorder recorder = new Recorder();
        EventBus.getInstance().subscribe(DomainEvent.class, recorder);
        EventBus.getInstance().publish(new Events.HoursLogged(1, 1, BigDecimal.ONE));
        EventBus.getInstance().unsubscribe(DomainEvent.class, recorder);
        EventBus.getInstance().publish(new Events.HoursLogged(1, 1, BigDecimal.ONE));
        assertEquals(1, recorder.seen.size());
    }

    public void testAFailingObserverDoesNotStopTheOthers() {
        Recorder recorder = new Recorder();
        EventBus.getInstance().subscribe(Events.HoursLogged.class, event -> {
            throw new IllegalStateException("observer failure (expected in this test)");
        });
        EventBus.getInstance().subscribe(Events.HoursLogged.class, recorder);
        EventBus.getInstance().publish(new Events.HoursLogged(1, 1, BigDecimal.ONE));
        assertEquals(1, recorder.seen.size());
    }

    public void testRecordingADonationNotifiesAuditDashboardAndDonor() {
        int auditBefore = app.store.audit().count();
        Donation donation = new Donation();
        donation.setDonorId(3);
        donation.setAmount(new BigDecimal("750"));
        donation.setDonationTypeId(lookupId(LookupTable.DONATION_TYPES, "general"));
        donation.setPaymentMethodId(lookupId(LookupTable.PAYMENT_METHODS, "card"));
        app.donations.record(donation);

        assertEquals("Received", donation.getStatus());
        assertEquals("AuditLogObserver wrote a line", auditBefore + 1, app.store.audit().count());
        assertEquals(Integer.valueOf(1), app.counters.counts().get("DonationReceived"));
        assertEquals(new BigDecimal("750.00"), app.counters.amountReceived());
        List<Message> thanks = app.store.messages().where(m -> m.getTopic().equals("thank_you"));
        assertEquals(1, thanks.size());
        assertEquals(3, thanks.get(0).getRecipientId());
        assertFalse("the outbox received the simulated message", app.outbox.tail(1).isEmpty());
    }

    public void testPledgesGetTheirThankYouOnlyWhenReceived() {
        Donation pledge = new Donation();
        pledge.setDonorId(4);
        pledge.setAmount(new BigDecimal("1000"));
        pledge.setDonationTypeId(lookupId(LookupTable.DONATION_TYPES, "general"));
        pledge.setPaymentMethodId(lookupId(LookupTable.PAYMENT_METHODS, "pledge"));
        app.donations.record(pledge);
        assertEquals("Pledged", pledge.getStatus());
        assertTrue(app.store.messages().where(m -> m.getTopic().equals("thank_you")).isEmpty());

        app.donations.markReceived(pledge.getId());
        assertEquals(1, app.store.messages().where(m -> m.getTopic().equals("thank_you")).size());
    }

    public void testChangingAnEventLocationNotifiesItsAttendees() {
        Event event = app.store.events().get(1);
        int attendees = app.events.registrations(1).size();
        event.set("location", "New venue: Rod El Farag hall");
        app.records.update(EntitySpecs.EVENTS, event);

        List<Message> updates = app.store.messages().where(m -> m.getTopic().equals("event_update"));
        assertTrue(attendees > 0);
        assertEquals(attendees, updates.size());
        assertTrue(updates.get(0).getBody().contains("Rod El Farag"));
    }
}
