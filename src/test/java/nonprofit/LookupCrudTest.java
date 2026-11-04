package nonprofit;

import java.util.List;

import nonprofit.model.LookupItem;
import nonprofit.model.repository.LookupTable;

/** CRUD look-up tables: each table can be listed, created, edited, deactivated and deleted. */
public class LookupCrudTest extends WebTestCase {

    public void testAllSixLookupTablesAreSeeded() {
        assertEquals(6, LookupTable.values().length);
        for (LookupTable table : LookupTable.values()) {
            assertTrue(table.title(), app.store.lookup(table).count() >= 5);
        }
    }

    public void testCreateEditDeactivateAndDeleteInEveryTable() throws Exception {
        for (LookupTable table : LookupTable.values()) {
            String extra = table.hasExtra() ? table.extraChoices().keySet().iterator().next() : "";
            post("/admin/lookups/" + table.key() + "/new", "code", "sample_entry", "name", "Sample entry",
                    "name_ar", "عينة", "sort_order", "99", "active", "on", "extra", extra);
            LookupItem item = app.store.lookupByCode(table, "sample_entry");
            assertEquals("عينة", item.getNameAr());
            assertTrue(item.isActive());

            post("/admin/lookups/" + table.key() + "/" + item.getId() + "/edit", "code", "sample_entry",
                    "name", "Sample renamed", "sort_order", "99", "extra", extra);
            LookupItem edited = app.store.lookup(table).get(item.getId());
            assertEquals("Sample renamed", edited.getName());
            assertFalse("unticked checkbox = inactive", edited.isActive());

            post("/admin/lookups/" + table.key() + "/" + item.getId() + "/delete");
            assertTrue(table.title(), app.store.lookup(table).where(i -> i.getCode().equals("sample_entry")).isEmpty());
        }
    }

    public void testDuplicateOrMalformedCodesAreRejected() throws Exception {
        int before = app.store.lookup(LookupTable.SKILLS).count();
        assertTrue(post("/admin/lookups/skills/new", "code", "first_aid", "name", "Again").body()
                .contains("already exists"));
        assertTrue(post("/admin/lookups/skills/new", "code", "Bad Code!", "name", "X").body()
                .contains("lower-case"));
        assertEquals(before, app.store.lookup(LookupTable.SKILLS).count());
    }

    public void testAnEntryInUseCannotBeDeleted() throws Exception {
        LookupItem used = app.store.lookupByCode(LookupTable.DONATION_TYPES, "general");
        String page = post("/admin/lookups/donation_types/" + used.getId() + "/delete").body();
        assertTrue(page.contains("other records use it"));
        assertNotNull(app.store.lookup(LookupTable.DONATION_TYPES).get(used.getId()));
    }

    public void testDeactivatedEntriesDisappearFromForms() throws Exception {
        assertTrue(get("/records/volunteers/new").body().contains("Photography"));
        LookupItem photography = app.store.lookupByCode(LookupTable.SKILLS, "photography");
        photography.setActive(false);
        app.store.lookup(LookupTable.SKILLS).update(photography);
        assertFalse(get("/records/volunteers/new").body().contains("Photography"));
    }

    public void testLookupChangesAreAudited() throws Exception {
        post("/admin/lookups/event_types/new", "code", "webinar", "name", "Webinar");
        List<String> details = app.store.audit().all().stream().map(a -> a.getDetails()).toList();
        assertTrue(details.get(details.size() - 1).startsWith("Event types"));
    }
}
