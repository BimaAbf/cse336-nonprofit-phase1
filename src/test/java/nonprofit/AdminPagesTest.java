package nonprofit;

import nonprofit.core.DomainException;
import nonprofit.patterns.facade.interfaces.NonProfitFacade;

/** Admin pages: audit log, system (payment gateway switch) and who may open them. */
public class AdminPagesTest extends WebTestCase {

    public void testTheAuditLogShowsDomainEventsNewestFirst() throws Exception {
        app.facade.changeEventState(3, "open");
        assertEquals("EventUpdated", app.facade.auditLog().get(0).getAction());
        assertTrue(get("/admin/audit").body().contains("AuditLogObserver"));
    }

    public void testTheSystemPageSwitchesThePaymentGateway() throws Exception {
        NonProfitFacade.SystemOverview system = app.facade.systemOverview();
        assertTrue(system.tableSizes().get("User accounts") >= 3);
        assertEquals("nilepay", system.currentGateway());

        assertTrue(get("/admin/system").body().contains("Design patterns in this system"));
        assertTrue(post("/admin/system/gateway", "gateway", "pyramid").body().contains("Pyramid Card"));
        assertEquals("Pyramid Card", app.donations.paymentGatewayName());
        try {
            app.facade.choosePaymentGateway("paypal");
            fail("unknown gateway");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().contains("paypal"));
        }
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
