package nonprofit.controller;

import java.util.function.Function;
import java.util.stream.Collectors;

import nonprofit.App;
import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.model.repository.LookupTable;
import nonprofit.view.DocumentView;
import nonprofit.view.VolunteerView;

/** Volunteer Management controller: a volunteer's profile, assignments and total hours. */
public final class VolunteerController {

    private final App app;

    public VolunteerController(App app) {
        this.app = app;
    }

    public void register(Router router) {
        router.get("/volunteers/{id}", this::detail);
        router.get("/volunteers/{id}/certificate", r -> Response.html(
                DocumentView.render(app.documents.volunteerCertificate(r.id("id")), "/volunteers/" + r.id("id"))));
    }

    private Response detail(Request request) {
        long id = request.id("id");
        Volunteer volunteer = app.store.volunteers().get(id);
        return Response.html(VolunteerView.render(request, volunteer, app.store.lookupNames(LookupTable.SKILLS),
                app.volunteers.assignmentsForVolunteer(id),
                app.store.events().all().stream().collect(Collectors.toMap(Event::getId, Function.identity())),
                app.volunteers.totalHours(id), app.documents.canIssueCertificate(id)));
    }
}
