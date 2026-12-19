package nonprofit;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;
import nonprofit.model.EventRegistration;
import nonprofit.model.VolunteerAssignment;
import nonprofit.patterns.command.AssignVolunteerCommand;
import nonprofit.patterns.command.ChangeEventStateCommand;
import nonprofit.patterns.command.Command;
import nonprofit.patterns.command.CommandInvoker;
import nonprofit.patterns.command.DeleteDonationCommand;
import nonprofit.patterns.command.LogHoursCommand;
import nonprofit.patterns.command.MacroCommand;
import nonprofit.patterns.command.MarkDonationReceivedCommand;
import nonprofit.patterns.command.RecordDistributionCommand;
import nonprofit.patterns.command.RegisterAttendeeCommand;
import nonprofit.patterns.command.SendEventReminderCommand;
import nonprofit.patterns.command.SetAttendanceCommand;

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
        assertEquals("fake action", invoker.nextUndo().orElseThrow());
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

    public void testEventStateChangeIsUndoneEvenAgainstTheStateRules() {
        invoker().run(new ChangeEventStateCommand(app.events, 1, "complete"));
        assertEquals("Completed", app.events.get(1).getStatus());
        // a Completed event is final for the State pattern, but undo restores it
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
        AssignVolunteerCommand assign = new AssignVolunteerCommand(app.volunteers, 1, 8, "balanced");
        invoker().run(assign);
        VolunteerAssignment assignment = app.volunteers.assignmentsForEvent(1).stream()
                .filter(a -> a.getVolunteerId() == 8).findFirst().orElseThrow();
        invoker().run(new LogHoursCommand(app.volunteers, assignment.getId(), "3.5"));
        assertEquals(new BigDecimal("3.5"), app.volunteers.assignment(assignment.getId()).getHours().stripTrailingZeros());

        invoker().undoLast();
        assertEquals(0, app.volunteers.assignment(assignment.getId()).getHours().signum());
        invoker().undoLast();
        assertTrue(app.volunteers.assignmentsForEvent(1).stream().noneMatch(a -> a.getVolunteerId() == 8));
    }

    public void testRemindersAreLoggedButSkippedByUndo() {
        invoker().run(new ChangeEventStateCommand(app.events, 3, "open"));
        int before = app.store.messages().count();
        SendEventReminderCommand reminder = invoker().run(new SendEventReminderCommand(app.communication, 1));
        assertEquals(app.events.registrations(1).size(), reminder.attempts());
        assertTrue(reminder.sent() > 0);
        assertTrue(app.store.messages().count() > before);
        assertTrue(app.store.messages().any(m -> "event_reminder".equals(m.getTopic())));
        assertFalse(invoker().history().get(0).undoable());

        invoker().undoLast(); // skips the reminder, undoes the state change
        assertEquals("Planned", app.events.get(3).getStatus());
        assertEquals("Done", invoker().history().get(0).status());
        try {
            invoker().run(new SendEventReminderCommand(app.communication, 5));
            fail("no reminders for a completed event");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().contains("upcoming"));
        }
    }

    public void testMacroCommandChecksEveryoneInAndUndoesAsOne() {
        List<Command> steps = app.events.registrations(1).stream()
                .map(r -> (Command) new SetAttendanceCommand(app.events, r.getId(), true)).toList();
        MacroCommand macro = invoker().run(new MacroCommand("Everyone present", steps));
        assertTrue(app.events.registrations(1).stream().allMatch(EventRegistration::isAttended));
        assertEquals(1, invoker().history().size());
        assertTrue(invoker().history().get(0).description().contains(macro.size() + " steps"));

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

    public void testDonationCommandsUndo() {
        Donation pledged = app.store.donations().where(d -> !d.isReceived()).get(0);
        invoker().run(new MarkDonationReceivedCommand(app.donations, pledged.getId()));
        assertTrue(app.donations.get(pledged.getId()).isReceived());
        invoker().undoLast();
        assertEquals("Pledged", app.donations.get(pledged.getId()).getStatus());

        int count = app.store.donations().count();
        invoker().run(new DeleteDonationCommand(app.donations, pledged.getId()));
        assertEquals(count - 1, app.store.donations().count());
        invoker().undoLast();
        assertEquals(count, app.store.donations().count());
        assertEquals(pledged.getAmount(), app.donations.get(pledged.getId()).getAmount());
    }

    public void testRegistrationAndDistributionUndo() {
        int registrations = app.events.registrations(2).size();
        invoker().run(new RegisterAttendeeCommand(app.events, 2, "Undo Guest", "undo@example.com", ""));
        assertEquals(registrations + 1, app.events.registrations(2).size());
        invoker().undoLast();
        assertEquals(registrations, app.events.registrations(2).size());

        int distributions = app.beneficiaries.distributionsFor(1).size();
        invoker().run(new RecordDistributionCommand(app.beneficiaries, 1, "Blanket", "2", "150"));
        assertEquals(distributions + 1, app.beneficiaries.distributionsFor(1).size());
        invoker().undoLast();
        assertEquals(distributions, app.beneficiaries.distributionsFor(1).size());
    }

    public void testAnUndoThatNoLongerFitsIsReportedAndDropped() {
        invoker().run(new ChangeEventStateCommand(app.events, 3, "open"));
        invoker().run(new RegisterAttendeeCommand(app.events, 3, "Gone Guest", "gone@example.com", ""));
        long id = app.events.registrations(3).get(0).getId();
        app.store.registrations().delete(id); // removed some other way
        try {
            invoker().undoLast();
            fail("the registration no longer exists");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().startsWith("Could not undo"));
        }
        assertEquals("Undo failed", invoker().history().get(0).status());
        invoker().undoLast(); // moves on to the next action
        assertEquals("Planned", app.events.get(3).getStatus());
    }

    public void testThePagesOfferUndoAndShowTheHistory() throws Exception {
        String page = post("/events/3/state/open").body();
        assertTrue(page.contains("The event is now"));
        assertTrue(page.contains("action=\"/history/undo\""));
        assertTrue(get("/admin/history").body().contains("Event &#39;"));

        page = post("/history/undo").body();
        assertTrue(page.contains("Undone:"));
        assertEquals("Planned", app.events.get(3).getStatus());

        page = post("/events/1/check-in-all").body();
        assertTrue(page.contains("attendee(s) marked present"));
        page = post("/events/1/remind").body();
        assertTrue(page.contains("Reminders:"));
        assertTrue(get("/events/1").body().contains("Send reminder"));
        page = post("/history/undo").body();
        assertTrue(app.events.registrations(1).stream().noneMatch(EventRegistration::isAttended));
        page = post("/history/undo").body();
        assertTrue(page.contains("nothing to undo"));
    }
}
