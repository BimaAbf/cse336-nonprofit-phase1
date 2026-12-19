package nonprofit;

import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.patterns.facade.NonProfitFacade;
import nonprofit.model.Donor;
import nonprofit.model.Entity;
import nonprofit.model.spec.EntitySpecs;

/** Admin pages (audit log, system, users, history) and searching the core module lists. */
public class AdminPagesTest extends WebTestCase {

    public void testSearchFindsRecordsByNameOrText() {
        Donor first = app.store.donors().all().get(0);
        String part = first.getFullName().split(" ")[0];
        List<Entity> found = app.facade.listRecords(EntitySpecs.byKey("donors"), part.toUpperCase());
        assertFalse(found.isEmpty());
        assertTrue(found.size() < app.store.donors().count());
        assertTrue(app.facade.listRecords(EntitySpecs.byKey("donors"), "no-such-name-xyz").isEmpty());
        assertEquals(app.store.donors().count(), app.facade.listRecords(EntitySpecs.byKey("donors"), " ").size());
    }

    public void testDonationsFilterByStatusAndDonor() {
        long pledged = app.store.donations().where(d -> !d.isReceived()).size();
        assertEquals(pledged, app.facade.donations("", "Pledged").size());
        String donor = app.store.donors().get(1).getFullName();
        assertTrue(app.facade.donations(donor, "").stream().allMatch(d -> d.getDonorId() == 1));
    }

    public void testSearchBoxesOnThePages() throws Exception {
        String page = get("/donations?status=Pledged").body();
        assertTrue(page.contains("donation(s) found"));
        assertTrue(page.contains("<option value=\"Pledged\" selected>"));
        page = get("/records/volunteers?q=zzzz").body();
        assertTrue(page.contains("0 record(s) matching &quot;zzzz&quot;") || page.contains("0 record(s) matching \"zzzz\""));
    }

    public void testAuditLogFiltersByActionAndText() throws Exception {
        app.facade.changeEventState(3, "open");
        NonProfitFacade.AuditPage all = app.facade.auditLog("", "");
        assertTrue(all.total() > 0);
        assertTrue(all.actions().contains("EventUpdated"));
        NonProfitFacade.AuditPage updates = app.facade.auditLog("EventUpdated", "");
        assertTrue(updates.entries().stream().allMatch(e -> e.getAction().equals("EventUpdated")));
        assertTrue(get("/admin/audit?action=EventUpdated").body().contains("AuditLogObserver"));
    }

    public void testSystemPageShowsSettingsWithoutSecretsAndSwitchesTheGateway() throws Exception {
        NonProfitFacade.SystemOverview system = app.facade.systemOverview();
        assertEquals("(set, hidden)", system.settings().get("social.facebook.access_token"));
        assertEquals("(set, hidden)", system.settings().get("payment.pyramid.api_key"));
        assertEquals("Nour Community Foundation", system.settings().get("organisation.name"));
        assertTrue(system.tableSizes().get("User accounts") >= 3);
        assertEquals("FacebookPageAdapter", system.channelFactory().get("facebook"));

        String page = get("/admin/system").body();
        assertTrue(page.contains("Design patterns in this system"));
        assertFalse(page.contains("SIMULATED-TOKEN-not-real"));
        page = post("/admin/system/gateway", "gateway", "pyramid").body();
        assertTrue(page.contains("Pyramid Card"));
        assertEquals("Pyramid Card", app.donations.paymentGatewayName());
        try {
            app.facade.choosePaymentGateway("paypal");
            fail("unknown gateway");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().contains("paypal"));
        }
    }

    public void testObserverFailuresAreKeptForTheSystemPageNotPrinted() {
        app.bus.subscribe(nonprofit.patterns.observer.Events.HoursLogged.class, e -> {
            throw new IllegalStateException("broken observer");
        });
        app.facade.logHours(app.volunteers.assignmentsForEvent(1).isEmpty()
                ? assignOne() : app.volunteers.assignmentsForEvent(1).get(0).getId(), "2");
        assertTrue(app.facade.systemOverview().observerFailures().get(0).contains("broken observer"));
    }

    private long assignOne() {
        app.facade.assignVolunteer(1, 9, "balanced");
        return app.volunteers.assignmentsForEvent(1).get(0).getId();
    }

    public void testOnlyAdminsSeeTheAdminPages() throws Exception {
        signInAs("staff", "Staff#2026");
        assertEquals(403, get("/admin/audit").statusCode());
        assertEquals(403, get("/admin/system").statusCode());
        assertFalse(get("/").body().contains("href=\"/admin/system\""));
        assertTrue(post("/admin/system/gateway", "gateway", "pyramid").body().contains("Access denied"));
        assertEquals("NilePay", app.donations.paymentGatewayName());
    }
}
