package nonprofit.controller;

import nonprofit.App;
import nonprofit.core.DomainException;
import nonprofit.model.Volunteer;
import nonprofit.view.Layout;
import nonprofit.view.VolunteerView;

/** Volunteer module. */
public class VolunteerController extends CrudController {
    public VolunteerController(App app) {
        super(app);
    }

    protected String base() {
        return "/volunteers";
    }

    protected String title() {
        return "Volunteers";
    }

    protected String listPage() {
        return VolunteerView.list(app.store.volunteers.all());
    }
}
