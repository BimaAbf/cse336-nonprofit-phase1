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
}
