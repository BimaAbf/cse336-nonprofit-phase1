package nonprofit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import nonprofit.model.Donor;
import nonprofit.model.VolunteerAssignment;
import nonprofit.model.repository.LookupTable;

/** MVC: the layers stay separated, and the running server answers every admin page with HTTP 200. */
public class MvcSmokeTest extends WebTestCase {

    private static final Path MAIN = Path.of("src", "main", "java", "nonprofit");

    private static List<String> sources(String... packagePath) throws IOException {
        List<String> texts = new ArrayList<>();
        try (Stream<Path> files = Files.walk(MAIN.resolve(Path.of("", packagePath)))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                texts.add(file.getFileName() + "\n" + Files.readString(file, StandardCharsets.UTF_8));
            }
        }
        return texts;
    }

    // ---------------------------------------------------------------- layer rules
    public void testTheModelKnowsNothingAboutHttpViewsOrControllers() throws IOException {
        for (String source : sources("model")) {
            assertFalse(source, source.contains("import nonprofit.view"));
            assertFalse(source, source.contains("import nonprofit.controller"));
            assertFalse(source, source.contains("com.sun.net.httpserver"));
        }
    }

    public void testViewsOnlyRenderTheyNeverChangeData() throws IOException {
        for (String source : sources("view")) {
            assertFalse(source, source.contains(".add(") || source.contains(".update(") || source.contains(".delete("));
            assertFalse(source, source.contains("import nonprofit.model.service.") && source.contains("Service("));
        }
    }

    public void testControllersDoNotContainPageMarkup() throws IOException {
        for (String source : sources("controller")) {
            assertFalse(source, source.contains("<table") || source.contains("<form") || source.contains("<h1"));
        }
    }

    /** Facade: controllers reach the system only through NonProfitFacade. */
    public void testControllersOnlyTalkToTheFacade() throws IOException {
        for (String source : sources("controller")) {
            assertFalse(source, source.contains("import nonprofit.App;"));
            // Only the sign-in manager may be used directly; every service goes through the facade.
            assertFalse(source, source.matches("(?s).*import nonprofit\\.model\\.service\\.\\w*Service;.*"));
            assertFalse(source, source.contains("import nonprofit.model.repository.DataStore"));
            assertFalse(source, source.contains("import nonprofit.patterns.command."));
        }
        for (String source : sources("patterns", "facade")) {
            assertFalse(source, source.contains("import nonprofit.view") || source.contains("import nonprofit.controller"));
        }
    }

    // ---------------------------------------------------------------- the main pages answer
    private static final List<String> MAIN_PAGES = List.of("/", "/donations", "/donations/new", "/impact",
            "/communication", "/records/donors", "/records/volunteers", "/records/events", "/records/beneficiaries",
            "/records/donors/new", "/donors/1", "/events/1", "/events/1?strategy=skills", "/admin/lookups",
            "/admin/history", "/admin/users", "/admin/audit", "/admin/system", "/static/admin.css");

    public void testTheMainPagesReturn200() throws Exception {
        List<String> failures = new ArrayList<>();
        for (String url : MAIN_PAGES) {
            int status = get(url).statusCode();
            if (status != 200) {
                failures.add(status + " " + url);
            }
        }
        assertEquals("failing pages: " + failures, 0, failures.size());
    }

    public void testUnknownPagesAndRecordsReturn404() throws Exception {
        assertEquals(404, get("/records/unicorns").statusCode());
        assertEquals(404, get("/donors/9999").statusCode());
        assertEquals(404, get("/admin/lookups/planets").statusCode());
        assertEquals(404, get("/no/such/page").statusCode());
    }

    // ---------------------------------------------------------------- flows through the pages
    public void testDonorCrudThroughThePagesSurvivesARestart() throws Exception {
        assertEquals(303, postDirect("/records/donors/new", "full_name", "Test Donor Sample", "donor_type", "individual",
                "email", "t@example.com", "preferred_language", "en", "preferred_channel", "email",
                "consent_email", "on").statusCode());
        Donor donor = app.store.donors().where(d -> d.getFullName().equals("Test Donor Sample")).get(0);
        assertTrue(donor.isConsentEmail());
        assertFalse(donor.isConsentSms());

        post("/records/donors/" + donor.getId() + "/edit", "full_name", "Renamed Donor Sample", "donor_type", "corporate",
                "email", "t@example.com", "preferred_language", "ar", "preferred_channel", "email");
        assertEquals("Renamed Donor Sample", app.store.donors().get(donor.getId()).getFullName());
        assertTrue(get("/records/donors").body().contains("Renamed Donor Sample"));

        App restarted = new App(dataDir);    // a new process would read the same data file
        assertEquals("Renamed Donor Sample", restarted.store.donors().get(donor.getId()).getFullName());

        post("/records/donors/" + donor.getId() + "/delete");
        assertTrue(app.store.donors().where(d -> d.getId() == donor.getId()).isEmpty());
    }

    public void testRequiredFieldsAreEnforced() throws Exception {
        int before = app.store.events().count();
        String page = post("/records/events/new", "title", "").body();
        assertTrue(page.contains("Title is required."));
        assertEquals(before, app.store.events().count());
    }

    public void testADonorWithDonationsCannotBeDeleted() throws Exception {
        String page = post("/records/donors/1/delete").body();
        assertTrue(page.contains("donations are recorded for them"));
        assertNotNull(app.store.donors().get(1));
    }

    public void testTheRecordDonationPageRunsTheWholeFlow() throws Exception {
        String page = post("/donations/new", "donor_id", "2", "amount", "1,250.50",
                "donation_type_id", String.valueOf(lookupId(LookupTable.DONATION_TYPES, "general")),
                "payment_method_id", String.valueOf(lookupId(LookupTable.PAYMENT_METHODS, "card"))).body();
        assertTrue(page.contains("status &#39;Received&#39;"));
        assertTrue(app.store.donations().any(d -> d.getAmount().toPlainString().equals("1250.50")));
    }

    public void testRegistrationAssignmentAndHoursPages() throws Exception {
        post("/events/1/register", "attendee_name", "Guest Sample", "attendee_email", "g@example.com");
        assertTrue(app.events.registrations(1).stream().anyMatch(r -> r.getAttendeeName().equals("Guest Sample")));
        assertTrue(app.store.messages().any(m -> m.getTopic().equals("ticket_confirmation")));

        long volunteerId = app.store.volunteers().all().get(0).getId();
        post("/events/1/assign", "volunteer_id", String.valueOf(volunteerId), "strategy", "skills");
        VolunteerAssignment assignment = app.volunteers.assignmentsForEvent(1).get(0);
        assertEquals("skills", assignment.getMatchStrategy());
        post("/assignments/" + assignment.getId() + "/hours", "hours", "4.5");
        assertEquals("4.50", app.store.assignments().get(assignment.getId()).getHours().toPlainString());
    }

    public void testTheCommunicationPageSendsAnAnnouncement() throws Exception {
        String page = post("/communication/send", "audience", "volunteers", "subject", "Meeting",
                "body", "Team meeting on Saturday.", "urgent", "true").body();
        assertTrue(page.contains("message(s) sent"));
        assertTrue(app.store.messages().any(m -> m.getTopic().equals("announcement")));
        assertTrue(get("/communication").body().contains("Meeting"));
    }
}
