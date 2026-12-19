package nonprofit;

import java.util.ArrayList;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;
import nonprofit.model.EventRegistration;
import nonprofit.patterns.command.classes.AssignVolunteerCommand;
import nonprofit.patterns.command.classes.ChangeEventStateCommand;
import nonprofit.patterns.command.classes.CommandInvoker;
import nonprofit.patterns.command.classes.DeleteDonationCommand;
import nonprofit.patterns.command.classes.MacroCommand;
import nonprofit.patterns.command.classes.RegisterAttendeeCommand;
import nonprofit.patterns.command.classes.SetAttendanceCommand;
import nonprofit.patterns.command.interfaces.Command;

/**
 * Command: actions are objects with execute()/undo(), run and undone by the CommandInvoker.
 * Sample data: events 1-2 Open (with registrations), 3-4 Planned, 5 Completed, 6 Cancelled.
 */
public class CommandTest extends WebTestCase {

    private CommandInvoker invoker() {
        return app.commands;
    }

    public void testTheInvokerOnlyKnowsTheCommandInterface() {
        List<String> calls = new ArrayList<>();
        Command fake = new Command() {
            public void execute() { calls.add("execute"); }
            public void undo() { calls.add("undo"); }
            public String description() { return "fake action"; }
        };
        CommandInvoker invoker = new CommandInvoker();
        invoker.run(fake);
        assertEquals("fake action", invoker.undoLast());
        assertEquals(List.of("execute", "undo"), calls);
        assertEquals("Undone", invoker.history().get(0).status());
        try {
            invoker.undoLast();
            fail("nothing left to undo");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().contains("nothing to undo"));
        }
    }

    public void testEventStateChangeIsUndone() {
        invoker().run(new ChangeEventStateCommand(app.events, 1, "complete"));
        assertEquals("Completed", app.events.get(1).getStatus());
        invoker().undoLast();
        assertEquals("Open", app.events.get(1).getStatus());
    }

    public void testAFailedCommandIsNotAddedToTheHistory() {
        try {
            invoker().run(new ChangeEventStateCommand(app.events, 5, "open"));
            fail("a completed event cannot be opened");
        } catch (DomainException expected) {
            assertTrue(invoker().history().isEmpty());
        }
    }

    public void testUndoGoesBackwardsOneActionAtATime() {
        int registrations = app.events.registrations(2).size();
        invoker().run(new AssignVolunteerCommand(app.volunteers, 1, 8, "balanced"));
        invoker().run(new RegisterAttendeeCommand(app.events, 2, "Undo Guest", "undo@example.com", ""));
        assertEquals(registrations + 1, app.events.registrations(2).size());

        invoker().undoLast();
        assertEquals(registrations, app.events.registrations(2).size());
        invoker().undoLast();
        assertTrue(app.volunteers.assignmentsForEvent(1).stream().noneMatch(a -> a.getVolunteerId() == 8));
    }

    public void testADeletedDonationComesBack() {
        Donation gift = app.store.donations().all().get(0);
        int count = app.store.donations().count();
        invoker().run(new DeleteDonationCommand(app.donations, gift.getId()));
        assertEquals(count - 1, app.store.donations().count());
        invoker().undoLast();
        assertEquals(count, app.store.donations().count());
        assertEquals(gift.getAmount(), app.donations.get(gift.getId()).getAmount());
    }

    public void testMacroCommandChecksEveryoneInAndUndoesAsOne() {
        List<Command> steps = app.events.registrations(1).stream()
                .map(r -> (Command) new SetAttendanceCommand(app.events, r.getId(), true)).toList();
        invoker().run(new MacroCommand("Everyone present", steps));
        assertTrue(app.events.registrations(1).stream().allMatch(EventRegistration::isAttended));
        assertEquals(1, invoker().history().size());

        invoker().undoLast();
        assertTrue(app.events.registrations(1).stream().noneMatch(EventRegistration::isAttended));
    }

    public void testAMacroThatFailsHalfWayIsRolledBack() {
        long first = app.events.registrations(1).get(0).getId();
        Command broken = new Command() {
            public void execute() { throw new DomainException("step 2 failed"); }
            public void undo() { }
            public String description() { return "broken"; }
        };
        try {
            invoker().run(new MacroCommand("half", List.of(new SetAttendanceCommand(app.events, first, true), broken)));
            fail("the macro must fail");
        } catch (DomainException expected) {
            assertFalse(app.events.registration(first).isAttended());
            assertTrue(invoker().history().isEmpty());
        }
    }

    public void testThePagesOfferUndoAndShowTheHistory() throws Exception {
        String page = post("/events/3/state/open").body();
        assertTrue(page.contains("action=\"/history/undo\""));
        assertTrue(get("/admin/history").body().contains("Event &#39;"));

        assertTrue(post("/history/undo").body().contains("Undone:"));
        assertEquals("Planned", app.events.get(3).getStatus());

        assertTrue(post("/events/1/check-in-all").body().contains("attendee(s) marked present"));
        post("/history/undo");
        assertTrue(app.events.registrations(1).stream().noneMatch(EventRegistration::isAttended));
        assertTrue(post("/history/undo").body().contains("nothing to undo"));
    }
}
