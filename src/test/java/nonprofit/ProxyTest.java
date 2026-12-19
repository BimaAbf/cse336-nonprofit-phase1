package nonprofit;

import java.lang.reflect.InvocationHandler;
import java.math.BigDecimal;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import nonprofit.core.AccessDeniedException;
import nonprofit.core.DomainException;
import nonprofit.patterns.facade.NonProfitFacade;
import nonprofit.model.Donation;
import nonprofit.model.Role;
import nonprofit.model.User;
import nonprofit.model.repository.LookupTable;
import nonprofit.model.spec.EntitySpecs;
import nonprofit.patterns.proxy.SecuredFacadeProxy;

/**
 * Proxy: SecuredFacadeProxy has the same interface as the real facade and checks the signed-in
 * user's role before passing a call on. Default accounts: admin, staff, viewer.
 */
public class ProxyTest extends WebTestCase {

    private User account(String username) {
        return app.users.list().stream().filter(u -> u.getUsername().equals(username)).findFirst().orElseThrow();
    }

    private NonProfitFacade as(String username) {
        return new SecuredFacadeProxy(app.facade, account(username));
    }

    private Donation cashGift() {
        Donation gift = new Donation();
        gift.setDonorId(1);
        gift.setAmount(new BigDecimal("50"));
        gift.setDonationTypeId(lookupId(LookupTable.DONATION_TYPES, "general"));
        gift.setPaymentMethodId(lookupId(LookupTable.PAYMENT_METHODS, "cash"));
        return gift;
    }

    private static void assertDenied(Runnable call) {
        try {
            call.run();
            fail("the proxy must refuse this call");
        } catch (AccessDeniedException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().startsWith("Access denied")
                    || expected.getMessage().startsWith("Please sign in"));
        }
    }

    public void testTheProxyHasTheSameInterfaceAsTheRealSubject() {
        assertTrue(NonProfitFacade.class.isAssignableFrom(SecuredFacadeProxy.class));
        assertEquals(NonProfitFacade.class.getMethods().length,
                java.util.Arrays.stream(SecuredFacadeProxy.class.getDeclaredMethods())
                        .filter(m -> java.lang.reflect.Modifier.isPublic(m.getModifiers()) && !m.getName().equals("user"))
                        .count());
    }

    public void testARefusedCallNeverReachesTheRealFacade() {
        List<String> reached = new ArrayList<>();
        InvocationHandler recorder = (proxy, method, args) -> {
            reached.add(method.getName());
            if (method.getReturnType() == int.class) {
                return 0;
            }
            return method.getReturnType() == long.class ? (Object) 0L : null;
        };
        NonProfitFacade real = (NonProfitFacade) java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {NonProfitFacade.class}, recorder);
        NonProfitFacade viewer = new SecuredFacadeProxy(real, account("viewer"));
        viewer.dashboard();
        assertDenied(() -> viewer.recordDonation(cashGift()));
        assertDenied(() -> viewer.deleteDonation(1));
        assertDenied(() -> viewer.beneficiaryOverview(1));
        assertEquals(List.of("dashboard"), reached);
        assertDenied(() -> new SecuredFacadeProxy(real, null).dashboard());
    }

    public void testViewerReadsButCannotChangeOrSeePrivateData() {
        NonProfitFacade viewer = as("viewer");
        assertFalse(viewer.listRecords(EntitySpecs.byKey("donors"), "").isEmpty());
        assertNotNull(viewer.eventOverview(1, "balanced"));
        assertNotNull(viewer.volunteerCertificate(1));
        assertDenied(() -> viewer.listRecords(EntitySpecs.byKey("beneficiaries"), ""));
        assertDenied(() -> viewer.communicationOverview());
        assertDenied(() -> viewer.changeEventState(3, "open"));
        assertDenied(() -> viewer.undoLastAction());
        assertEquals("Planned", app.events.get(3).getStatus());
    }

    public void testStaffDoesTheDailyWorkButNotAdministration() {
        NonProfitFacade staff = as("staff");
        Donation saved = staff.recordDonation(cashGift());
        assertEquals("Received", saved.getStatus());
        staff.changeEventState(3, "open");
        staff.undoLastAction();
        assertNotNull(staff.beneficiaryOverview(1));
        assertDenied(() -> staff.deleteDonation(saved.getId()));
        assertDenied(() -> staff.deleteRecord(EntitySpecs.byKey("donors"), 1));
        assertDenied(() -> staff.deleteLookupItem(LookupTable.SKILLS, 1));
        assertDenied(() -> staff.users());
    }

    public void testAdminMayDoEverything() {
        NonProfitFacade admin = as("admin");
        Donation saved = admin.recordDonation(cashGift());
        admin.deleteDonation(saved.getId());
        assertEquals(3, admin.users().size());
        User extra = admin.createUser("helper", "Sample Helper", Role.VIEWER, "longpassword");
        admin.changeUserRole(extra.getId(), Role.STAFF);
        assertEquals(Role.STAFF, app.users.get(extra.getId()).getRole());
    }

    public void testPasswordsAreStoredOnlyAsSaltedHashes() {
        User admin = account("admin");
        assertTrue(admin.getPasswordHash().startsWith("pbkdf2$"));
        assertFalse(admin.getPasswordHash().contains("Admin#2026"));
        assertFalse(account("staff").getPasswordHash().equals(account("viewer").getPasswordHash()));
        assertTrue(app.users.authenticate("ADMIN ", "Admin#2026").isPresent());
        assertTrue(app.users.authenticate("admin", "admin#2026").isEmpty());
    }

    public void testEveryPageNeedsASignedInUser() throws Exception {
        signOut();
        HttpResponse<String> redirect = getDirect("/donations");
        assertEquals(303, redirect.statusCode());
        assertEquals("/login?next=%2Fdonations", redirect.headers().firstValue("Location").orElse(""));
        assertTrue(get("/").body().contains("please sign in"));
        assertEquals(303, postDirect("/events/3/state/open").statusCode());
        assertEquals("Planned", app.events.get(3).getStatus());
    }

    public void testSignInSetsASafeCookieAndRefusesWrongPasswords() throws Exception {
        signOut();
        HttpResponse<String> ok = postDirect("/login", "username", "staff", "password", "Staff#2026", "next", "/events/1");
        assertEquals(303, ok.statusCode());
        assertEquals("/events/1", ok.headers().firstValue("Location").orElse(""));
        String cookie = ok.headers().firstValue("Set-Cookie").orElse("");
        assertTrue(cookie, cookie.contains("HttpOnly") && cookie.contains("SameSite=Strict"));

        signOut();
        HttpResponse<String> wrong = post("/login", "username", "staff", "password", "nope");
        assertEquals(401, wrong.statusCode());
        assertTrue(wrong.body().contains("Wrong username or password"));
        // no open redirect after signing in
        assertEquals("/", postDirect("/login", "username", "staff", "password", "Staff#2026", "next", "//evil.example")
                .headers().firstValue("Location").orElse(""));
    }

    public void testFiveWrongPasswordsLockTheAccountForAWhile() throws Exception {
        signOut();
        for (int i = 0; i < 5; i++) {
            post("/login", "username", "viewer", "password", "wrong-" + i);
        }
        HttpResponse<String> locked = post("/login", "username", "viewer", "password", "Viewer#2026");
        assertTrue(locked.body().contains("Too many wrong passwords"));
        try {
            app.sessions.signIn("viewer", "Viewer#2026");
            fail("still locked");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().contains("Too many"));
        }
    }

    public void testViewerPagesHideAndRefuseWhatTheRoleMayNotDo() throws Exception {
        signInAs("viewer", "Viewer#2026");
        String dashboard = get("/").body();
        assertTrue(dashboard.contains("Sample Board Member"));
        assertFalse(dashboard.contains("Users and roles"));
        assertFalse(dashboard.contains("href=\"/records/beneficiaries\""));
        assertEquals(200, get("/events/1").statusCode());
        assertEquals(403, get("/records/beneficiaries").statusCode());
        assertEquals(403, get("/admin/users").statusCode());
        String page = post("/events/3/state/open").body();
        assertTrue(page.contains("Access denied: a Viewer account cannot change an event"));
        assertEquals("Planned", app.events.get(3).getStatus());
    }

    public void testAdminManagesAccountsAndADeactivatedUserIsSignedOut() throws Exception {
        String page = post("/admin/users/new", "username", "Helper", "display_name", "Sample Helper",
                "role", "STAFF", "password", "longpassword").body();
        assertTrue(page.contains("Account &#39;helper&#39; created."));
        User helper = account("helper");
        assertTrue(get("/admin/users").body().contains("Proxy:"));

        signInAs("helper", "longpassword");
        assertEquals(200, get("/records/beneficiaries").statusCode());
        signInAs("admin", "Admin#2026");
        post("/admin/users/" + helper.getId() + "/active?active=false");
        assertFalse(app.users.get(helper.getId()).isActive());
        assertTrue(signInAs("helper", "longpassword").body().contains("Wrong username or password"));
        signInAs("admin", "Admin#2026");

        page = post("/admin/users/" + account("admin").getId() + "/role", "role", "VIEWER").body();
        assertTrue(page.contains("At least one active Admin account must remain."));
        page = post("/admin/users/" + helper.getId() + "/password", "password", "short").body();
        assertTrue(page.contains("at least 8 characters"));
    }

    public void testSigningOutEndsTheSession() throws Exception {
        assertTrue(post("/logout").body().contains("You are signed out."));
        assertEquals(303, getDirect("/").statusCode());
    }
}
