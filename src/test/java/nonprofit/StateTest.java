package nonprofit;

import nonprofit.core.DomainException;
import nonprofit.model.Event;
import nonprofit.model.VolunteerAssignment;
import nonprofit.patterns.state.classes.CancelledState;
import nonprofit.patterns.state.classes.CompletedState;
import nonprofit.patterns.state.classes.EventStates;
import nonprofit.patterns.state.classes.OpenState;
import nonprofit.patterns.state.classes.PlannedState;

/**
 * State: the event lifecycle. Sample events: 1-2 Open, 3-4 Planned, 5 Completed, 6 Cancelled.
 */
public class StateTest extends WebTestCase {

    private static final long OPEN_EVENT = 1;
    private static final long PLANNED_EVENT = 3;
    private static final long COMPLETED_EVENT = 5;
    private static final long CANCELLED_EVENT = 6;

    private void assertRefused(Runnable action, String messagePart) {
        try {
            action.run();
            fail("expected a DomainException containing '" + messagePart + "'");
        } catch (DomainException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(messagePart));
        }
    }

    public void testTheContextDelegatesToItsCurrentStateObject() {
        Event event = new Event();
        assertTrue(event.state() instanceof PlannedState);
        event.open();
        assertTrue(event.state() instanceof OpenState);
        event.complete();
        assertTrue(event.state() instanceof CompletedState);
        assertEquals("Completed", event.getStatus());
    }

    public void testEachStateAllowsOnlyItsOwnTransitions() {
        Event planned = new Event();
        assertRefused(planned::complete, "Open it for registration first");
        assertRefused(planned::postpone, "already being planned");

        Event open = new Event();
        open.open();
        assertRefused(open::open, "already open");
        open.postpone();
        assertEquals("Planned", open.getStatus());

        Event completed = new Event();
        completed.open();
        completed.complete();
        assertRefused(completed::open, "final");
        assertRefused(completed::cancel, "final");
        assertRefused(completed::postpone, "final");
        assertTrue(completed.state().transitions().isEmpty());
    }

    public void testACancelledEventCanOnlyBeReinstated() {
        Event event = new Event();
        event.cancel();
        assertTrue(event.state() instanceof CancelledState);
        assertRefused(event::open, "Reinstate it first");
        assertRefused(event::complete, "did not take place");
        assertEquals(1, event.state().transitions().size());
        event.postpone();
        assertEquals("Planned", event.getStatus());
    }

    public void testUnknownStatusNamesAreRejected() {
        try {
            new Event().set("status", "Party");
            fail("an unknown status must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("not an event status"));
        }
    }

    public void testRegistrationIsOnlyPossibleWhileOpen() {
        assertRefused(() -> app.events.register(PLANNED_EVENT, "Guest", "g@example.com", ""), "Registration is closed");
        app.events.changeState(PLANNED_EVENT, "open");
        assertNotNull(app.events.register(PLANNED_EVENT, "Guest", "g@example.com", ""));
        app.events.changeState(PLANNED_EVENT, "complete");
        assertRefused(() -> app.events.register(PLANNED_EVENT, "Late", "l@example.com", ""), "Registration is closed");
    }

    public void testTheStateGuardsVolunteersAndHours() {
        long volunteer = app.store.volunteers().all().get(0).getId();
        assertRefused(() -> app.volunteers.assign(CANCELLED_EVENT, volunteer, "balanced"), "cannot be assigned");
        assertRefused(() -> app.volunteers.assign(COMPLETED_EVENT, volunteer, "balanced"), "cannot be assigned");

        VolunteerAssignment early = app.volunteers.assign(PLANNED_EVENT, volunteer, "balanced");
        assertRefused(() -> app.volunteers.logHours(early.getId(), "3"), "Hours cannot be logged");

        VolunteerAssignment done = app.volunteers.assignmentsForEvent(COMPLETED_EVENT).get(0);
        assertEquals("7.00", app.volunteers.logHours(done.getId(), "7").getHours().toPlainString());
    }

    public void testAStateChangeIsSavedAndAnnouncedToAttendees() {
        int updatesBefore = app.store.messages().where(m -> m.getTopic().equals("event_update")).size();
        app.events.changeState(OPEN_EVENT, "cancel");
        assertEquals("Cancelled", new App(dataDir).store.events().get(OPEN_EVENT).getStatus());
        assertTrue(app.store.messages().where(m -> m.getTopic().equals("event_update")).size() > updatesBefore);
        assertTrue(app.store.audit().any(a -> a.getDetails().contains("Status: Open -> Cancelled")));
    }

    public void testRestoreStateBypassesTheRulesForUndo() {
        app.events.restoreState(COMPLETED_EVENT, "Open");
        assertSame(EventStates.OPEN, app.store.events().get(COMPLETED_EVENT).state());
    }

    public void testTheEventPageOffersOnlyTheAllowedActions() throws Exception {
        String open = get("/events/" + OPEN_EVENT).body();
        assertTrue(open.contains("/events/1/state/complete"));
        assertTrue(open.contains("/events/1/state/cancel"));
        assertFalse(open.contains("/events/1/state/open"));
        assertTrue(open.contains("OpenState"));

        String completed = get("/events/" + COMPLETED_EVENT).body();
        assertFalse(completed.contains("/state/"));
        assertFalse(completed.contains("Register and issue ticket"));
    }

    public void testStateButtonsWorkAndRefusalsBecomeAnErrorMessage() throws Exception {
        String page = post("/events/" + PLANNED_EVENT + "/state/open").body();
        assertTrue(page.contains("Open for registration"));
        assertTrue(app.store.events().get(PLANNED_EVENT).isOpen());

        page = post("/events/" + COMPLETED_EVENT + "/state/open").body();
        assertTrue(page.contains("Cannot open this event"));
        assertEquals("Completed", app.store.events().get(COMPLETED_EVENT).getStatus());
    }

    public void testTheEditFormCannotChangeTheState() throws Exception {
        Event event = app.store.events().get(OPEN_EVENT);
        post("/records/events/" + OPEN_EVENT + "/edit", "title", event.getTitle(),
                "event_type_id", event.get("event_type_id"), "start_at", event.get("start_at"),
                "capacity", "40", "ticket_price", "0", "status", "Cancelled");
        assertEquals("Open", app.store.events().get(OPEN_EVENT).getStatus());
    }
}
