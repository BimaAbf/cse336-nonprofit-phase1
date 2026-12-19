package nonprofit.controller;

import java.util.List;
import java.util.stream.Collectors;

import nonprofit.App;
import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.command.AssignVolunteerCommand;
import nonprofit.patterns.command.ChangeEventStateCommand;
import nonprofit.patterns.command.Command;
import nonprofit.patterns.command.LogHoursCommand;
import nonprofit.patterns.command.MacroCommand;
import nonprofit.patterns.command.RegisterAttendeeCommand;
import nonprofit.patterns.command.SendEventReminderCommand;
import nonprofit.patterns.command.SetAttendanceCommand;
import nonprofit.view.DocumentView;
import nonprofit.view.EventView;

/**
 * Event Management controller: event page, registration/ticketing, attendance, matching, hours.
 * PATTERN: Command | ROLE: Client - each action is a Command object run by app.commands (the
 * Invoker), so it shows up in the action history and can be undone.
 */
public final class EventController {

    private final App app;

    public EventController(App app) {
        this.app = app;
    }

    public void register(Router router) {
        router.get("/events/{id}", this::detail);
        router.get("/events/{id}/attendance-report",
                r -> Response.html(DocumentView.render(app.documents.attendanceReport(r.id("id")), "/events/" + r.id("id"))));
        router.post("/events/{id}/state/{action}", r -> {
            Event event = app.commands.run(new ChangeEventStateCommand(app.events, r.id("id"), r.pathParam("action"))).event();
            return Response.redirectWithUndo("/events/" + event.getId(),
                    "The event is now '" + event.state().label() + "'.");
        });
        router.post("/events/{id}/register", r -> {
            app.commands.run(new RegisterAttendeeCommand(app.events, r.id("id"), r.param("attendee_name"),
                    r.param("attendee_email"), r.param("attendee_phone")));
            return Response.redirectWithUndo("/events/" + r.id("id"), "Attendee registered and ticket confirmation sent.");
        });
        router.post("/registrations/{id}/attendance", r -> {
            SetAttendanceCommand command = app.commands.run(new SetAttendanceCommand(app.events, r.id("id"),
                    Boolean.parseBoolean(r.param("attended"))));
            return Response.redirectWithUndo("/events/" + command.eventId(), "Attendance saved.");
        });
        router.post("/events/{id}/check-in-all", r -> {
            long id = r.id("id");
            List<Command> steps = app.events.registrations(id).stream().filter(reg -> !reg.isAttended())
                    .map(reg -> (Command) new SetAttendanceCommand(app.events, reg.getId(), true)).toList();
            if (steps.isEmpty()) {
                return Response.redirect("/events/" + id, "Everyone registered is already marked present.", "success");
            }
            app.commands.run(new MacroCommand("Marked everyone present at event #" + id, steps));
            return Response.redirectWithUndo("/events/" + id, steps.size() + " attendee(s) marked present.");
        });
        router.post("/events/{id}/remind", r -> {
            SendEventReminderCommand command = app.commands.run(new SendEventReminderCommand(app.communication, r.id("id")));
            return Response.redirect("/events/" + r.id("id"), "Reminders: " + command.sent() + " sent, "
                    + (command.attempts() - command.sent()) + " skipped (no consent or invalid address).", "success");
        });
        router.post("/events/{id}/assign", r -> {
            String strategy = r.param("strategy");
            app.commands.run(new AssignVolunteerCommand(app.volunteers, r.id("id"),
                    Long.parseLong(r.param("volunteer_id")), strategy));
            return Response.redirectWithUndo("/events/" + r.id("id") + "?strategy=" + strategy,
                    "Volunteer assigned and notified.");
        });
        router.post("/assignments/{id}/hours", r -> {
            LogHoursCommand command = app.commands.run(new LogHoursCommand(app.volunteers, r.id("id"), r.param("hours")));
            return Response.redirectWithUndo("/events/" + command.eventId(), "Hours saved.");
        });
    }

    private Response detail(Request request) {
        long id = request.id("id");
        Event event = app.store.events().get(id);
        String strategy = request.param("strategy").isBlank() ? "balanced" : request.param("strategy");
        return Response.html(EventView.render(request, new EventView.Data(event,
                app.store.lookup(LookupTable.EVENT_TYPES).get(event.getEventTypeId()).getName(),
                app.store.lookupNames(LookupTable.SKILLS), app.events.registrations(id),
                app.volunteers.assignmentsForEvent(id),
                app.store.volunteers().all().stream().collect(Collectors.toMap(Volunteer::getId, Volunteer::getFullName)),
                strategy, app.volunteers.suggest(id, strategy))));
    }
}
