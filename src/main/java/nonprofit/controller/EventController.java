package nonprofit.controller;


import nonprofit.patterns.facade.NonProfitFacade;
import nonprofit.model.Event;
import nonprofit.view.DocumentView;
import nonprofit.view.EventView;

/** Event Management controller: event page, registration/ticketing, attendance, matching, hours. */
public final class EventController {

    private final FacadeSource facades;

    public EventController(FacadeSource facades) {
        this.facades = facades;
    }

    private NonProfitFacade facade(Request request) {
        return facades.forRequest(request);
    }

    public void register(Router router) {
        router.get("/events/{id}", this::detail);
        router.get("/events/{id}/attendance-report",
                r -> Response.html(DocumentView.render(facade(r).attendanceReport(r.id("id")), "/events/" + r.id("id"))));
        router.post("/events/{id}/state/{action}", r -> {
            Event event = facade(r).changeEventState(r.id("id"), r.pathParam("action"));
            return Response.redirectWithUndo("/events/" + event.getId(),
                    "The event is now '" + event.state().label() + "'.");
        });
        router.post("/events/{id}/register", r -> {
            facade(r).registerAttendee(r.id("id"), r.param("attendee_name"), r.param("attendee_email"),
                    r.param("attendee_phone"));
            return Response.redirectWithUndo("/events/" + r.id("id"), "Attendee registered and ticket confirmation sent.");
        });
        router.post("/registrations/{id}/attendance", r -> {
            long eventId = facade(r).setAttendance(r.id("id"), Boolean.parseBoolean(r.param("attended")));
            return Response.redirectWithUndo("/events/" + eventId, "Attendance saved.");
        });
        router.post("/events/{id}/check-in-all", r -> {
            long id = r.id("id");
            int marked = facade(r).checkInEveryone(id);
            if (marked == 0) {
                return Response.redirect("/events/" + id, "Everyone registered is already marked present.", "success");
            }
            return Response.redirectWithUndo("/events/" + id, marked + " attendee(s) marked present.");
        });
        router.post("/events/{id}/remind", r -> {
            NonProfitFacade.Delivery delivery = facade(r).sendEventReminder(r.id("id"));
            return Response.redirect("/events/" + r.id("id"), "Reminders: " + delivery.sent() + " sent, "
                    + (delivery.attempted() - delivery.sent()) + " skipped (no consent or invalid address).", "success");
        });
        router.post("/events/{id}/assign", r -> {
            String strategy = r.param("strategy");
            facade(r).assignVolunteer(r.id("id"), Long.parseLong(r.param("volunteer_id")), strategy);
            return Response.redirectWithUndo("/events/" + r.id("id") + "?strategy=" + strategy,
                    "Volunteer assigned and notified.");
        });
        router.post("/assignments/{id}/hours", r -> {
            long eventId = facade(r).logHours(r.id("id"), r.param("hours"));
            return Response.redirectWithUndo("/events/" + eventId, "Hours saved.");
        });
    }

    private Response detail(Request request) {
        String strategy = request.param("strategy").isBlank() ? "balanced" : request.param("strategy");
        NonProfitFacade.EventOverview e = facade(request).eventOverview(request.id("id"), strategy);
        return Response.html(EventView.render(request, new EventView.Data(e.event(), e.eventType(), e.skillNames(),
                e.registrations(), e.assignments(), e.volunteerNames(), strategy, e.suggestions())));
    }
}
