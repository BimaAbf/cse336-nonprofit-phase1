package nonprofit;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.List;

import nonprofit.core.ValidationException;
import nonprofit.patterns.facade.NonProfitFacade;
import nonprofit.patterns.facade.NonProfitFacadeImpl;
import nonprofit.model.Donation;
import nonprofit.model.repository.LookupTable;
import nonprofit.model.spec.EntitySpecs;

/**
 * Facade: one interface hides the services, data store and command invoker from the controllers.
 * Sample data: events 1-2 Open with registrations, 5 Completed with volunteers 1-5.
 */
public class FacadeTest extends WebTestCase {

    private NonProfitFacade facade() {
        return app.facade;
    }

    public void testTheFacadeIsAnInterfaceWithOneImplementation() {
        assertTrue(NonProfitFacade.class.isInterface());
        assertTrue(facade() instanceof NonProfitFacadeImpl);
        for (Method method : NonProfitFacade.class.getMethods()) {
            assertTrue(method.getName(), Modifier.isAbstract(method.getModifiers()) || method.isDefault()
                    || method.getDeclaringClass() != NonProfitFacade.class);
        }
    }

    public void testOneCallCombinesSeveralSubsystems() {
        NonProfitFacade.EventOverview event = facade().eventOverview(1, "balanced");
        assertEquals(app.events.registrations(1).size(), event.registrations().size());
        assertFalse(event.eventType().isBlank());
        assertFalse(event.volunteerNames().isEmpty());
        assertFalse(event.suggestions().isEmpty());

        NonProfitFacade.VolunteerOverview volunteer = facade().volunteerOverview(1);
        assertTrue(volunteer.canIssueCertificate());
        assertEquals(app.volunteers.totalHours(1), volunteer.totalHours());

        NonProfitFacade.DonorOverview donor = facade().donorOverview(1);
        assertEquals(donor.donations().size(), donor.deductions().size());
    }

    public void testActionsGoThroughTheCommandInvoker() {
        assertEquals("Open", facade().changeEventState(3, "open").getStatus());
        facade().checkInEveryone(1);
        assertEquals(2, facade().actionHistory().size());
        assertTrue(facade().nextUndo().orElseThrow().startsWith("Marked everyone present"));
        facade().undoLastAction();
        facade().undoLastAction();
        assertEquals("Planned", app.events.get(3).getStatus());
    }

    public void testTheFacadeValidatesRequestsForTheControllers() {
        try {
            facade().sendAnnouncement("aliens", "Hi", "Text", false);
            fail("unknown audience");
        } catch (ValidationException expected) {
            assertTrue(expected.getMessage().contains("audience"));
        }
        NonProfitFacade.Delivery delivery = facade().sendAnnouncement("donors", "Hello", "News", false);
        assertTrue(delivery.sent() > 0);
        assertTrue(delivery.attempted() >= delivery.sent());
        assertEquals(2, facade().postOnSocialMedia(List.of("facebook", "x"), "Open day on Friday"));
    }

    public void testRecordsAndLookupsThroughTheFacade() {
        int donors = facade().listRecords(EntitySpecs.byKey("donors"), "").size();
        assertEquals(app.store.donors().count(), donors);
        assertEquals(app.lookups.options(LookupTable.PAYMENT_METHODS).size(),
                facade().lookupOptions(LookupTable.PAYMENT_METHODS).size());

        Donation gift = new Donation();
        gift.setDonorId(2);
        gift.setAmount(new BigDecimal("80"));
        gift.setDonationTypeId(app.store.lookupByCode(LookupTable.DONATION_TYPES, "general").getId());
        gift.setPaymentMethodId(app.store.lookupByCode(LookupTable.PAYMENT_METHODS, "cash").getId());
        Donation saved = facade().recordDonation(gift);
        assertEquals("Received", saved.getStatus());
        assertEquals(2, facade().deleteDonation(saved.getId()));
        facade().undoLastAction();
        assertEquals(0, new BigDecimal("80").compareTo(app.donations.get(saved.getId()).getAmount()));
    }

    public void testTheCommunicationPageStillValidates() throws Exception {
        String page = post("/communication/send", "audience", "donors", "subject", "", "body", "").body();
        assertTrue(page.contains("Choose an audience"));
    }
}
