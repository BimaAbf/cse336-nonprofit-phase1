package nonprofit.controller;

import java.util.stream.Collectors;

import nonprofit.App;
import nonprofit.model.Event;
import nonprofit.model.EventRegistration;
import nonprofit.model.Volunteer;
import nonprofit.model.VolunteerAssignment;
import nonprofit.model.repository.LookupTable;
import nonprofit.view.DocumentView;
import nonprofit.view.EventView;

/** Event Management controller: event page, registration/ticketing, attendance, matching, hours. */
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
            Event event = app.events.changeState(r.id("id"), r.pathParam("action"));
            return Response.redirect("/events/" + event.getId(),
                    "The event is now '" + event.state().label() + "'.", "success");
        });
        router.post("/events/{id}/register", r -> {
            app.events.register(r.id("id"), r.param("attendee_name"), r.param("attendee_email"), r.param("attendee_phone"));
            return Response.redirect("/events/" + r.id("id"), "Attendee registered and ticket confirmation sent.", "success");
        });
        router.post("/registrations/{id}/attendance", r -> {
            EventRegistration registration = app.events.setAttendance(r.id("id"), Boolean.parseBoolean(r.param("attended")));
            return Response.redirect("/events/" + registration.getEventId());
        });
        router.post("/events/{id}/assign", r -> {
            String strategy = r.param("strategy");
            app.volunteers.assign(r.id("id"), Long.parseLong(r.param("volunteer_id")), strategy);
            return Response.redirect("/events/" + r.id("id") + "?strategy=" + strategy,
                    "Volunteer assigned and notified.", "success");
        });
        router.post("/assignments/{id}/hours", r -> {
            VolunteerAssignment assignment = app.volunteers.logHours(r.id("id"), r.param("hours"));
            return Response.redirect("/events/" + assignment.getEventId(), "Hours saved.", "success");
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
