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

    protected String formPage(long id) {
        Volunteer v = new Volunteer();
        if (id > 0) {
            v = app.store.volunteers.get(id);
        }
        return VolunteerView.form(v);
    }

    protected void save(Request r) {
        Volunteer v = new Volunteer();
        v.id = r.optId("id");
        v.fullName = r.get("fullName");
        v.email = r.get("email");
        v.phone = r.get("phone");
        v.skills = r.get("skills");
        v.availability = r.get("availability");
        v.language = r.get("language");
        v.consentEmail = r.flag("consentEmail");
        v.consentSms = r.flag("consentSms");
        if (v.fullName.equals("")) {
            throw new DomainException("Name is required");
        }
        if (v.id == 0) {
            app.store.volunteers.add(v);
        } else {
            app.store.volunteers.update(v);
        }
    }

    protected void remove(long id) {
        app.store.volunteers.delete(id);
    }

    protected Response other(Request r) {
        if (!r.action().equals("view")) {
            return null;
        }
        Volunteer v = app.store.volunteers.get(r.id("id"));
        String body = VolunteerView.detail(v, app.volunteers.forVolunteer(v.id), app.volunteers.totalHours(v.id), app.store);
        return Response.page(Layout.page(v.fullName, body));
    }
}
