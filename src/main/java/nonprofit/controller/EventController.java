package nonprofit.controller;

import nonprofit.App;
import nonprofit.core.DomainException;
import nonprofit.core.Money;
import nonprofit.model.Event;
import nonprofit.patterns.strategy.matching.AvailabilityMatchStrategy;
import nonprofit.patterns.strategy.matching.BalancedMatchStrategy;
import nonprofit.patterns.strategy.matching.MatchingStrategy;
import nonprofit.patterns.strategy.matching.SkillMatchStrategy;
import nonprofit.view.EventView;
import nonprofit.view.Layout;

/** Event module: events, registrations, volunteer matching. */
public class EventController extends CrudController {
    public EventController(App app) {
        super(app);
    }

    protected String base() {
        return "/events";
    }

    protected String title() {
        return "Events";
    }

    protected String listPage() {
        return EventView.list(app.store.events.all());
    }

    protected String formPage(long id) {
        Event e = new Event();
        if (id > 0) {
            e = app.store.events.get(id);
        }
        return EventView.form(e, app.lookups.active("event_types"));
    }

    protected void save(Request r) {
        Event e = new Event();
        e.id = r.optId("id");
        e.title = r.get("title");
        e.eventType = r.get("eventType");
        e.status = r.get("status");
        e.date = r.date("date");
        e.location = r.get("location");
        e.capacity = r.num("capacity", 50);
        e.requiredSkills = r.get("requiredSkills");
        e.ticketPrice = Money.parse(r.get("ticketPrice"));
        if (e.title.equals("")) {
            throw new DomainException("Title is required");
        }
        app.events.save(e);
    }

    protected void remove(long id) {
        app.store.events.delete(id);
    }

    private MatchingStrategy strategy(String name) {
        if (name.equals("availability")) {
            return new AvailabilityMatchStrategy();
        }
        if (name.equals("balanced")) {
            return new BalancedMatchStrategy();
        }
        return new SkillMatchStrategy();
    }

    private Response back(long eventId) {
        return Response.redirect("/events/view?id=" + eventId);
    }

    protected Response other(Request r) {
        String a = r.action();
        if (a.equals("view")) {
            return view(r);
        }
        if (a.equals("register")) {
            app.events.register(r.id("id"), r.get("name"), r.get("email"));
            return back(r.id("id"));
        }
        if (a.equals("checkin")) {
            app.events.checkIn(r.id("reg"));
            return back(r.id("id"));
        }
        if (a.equals("assign")) {
            app.volunteers.assign(r.id("volunteer"), r.id("id"), strategy(r.get("strategy")));
            return back(r.id("id"));
        }
        if (a.equals("hours")) {
            app.volunteers.logHours(r.id("assignment"), Money.parse(r.get("hours")));
            return back(r.id("id"));
        }
        return null;
    }

    private Response view(Request r) {
        Event e = app.store.events.get(r.id("id"));
        String name = r.get("strategy");
        if (name.equals("")) {
            name = "skills";
        }
        String body = EventView.detail(e, app.events.registrations(e.id), app.volunteers.forEvent(e.id),
                app.volunteers.suggest(e.id, strategy(name)), name, app.store);
        return Response.page(Layout.page(e.title, body));
    }
}
