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
}
