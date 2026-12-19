package nonprofit.controller;

import nonprofit.patterns.facade.interfaces.NonProfitFacade;
import nonprofit.view.DocumentView;
import nonprofit.view.VolunteerView;

/** Volunteer Management controller: a volunteer's profile, assignments and total hours. */
public final class VolunteerController {

    private final FacadeSource facades;

    public VolunteerController(FacadeSource facades) {
        this.facades = facades;
    }

    private NonProfitFacade facade(Request request) {
        return facades.forRequest(request);
    }

    public void register(Router router) {
        router.get("/volunteers/{id}", this::detail);
        router.get("/volunteers/{id}/certificate", r -> Response.html(
                DocumentView.render(facade(r).volunteerCertificate(r.id("id")), "/volunteers/" + r.id("id"))));
    }

    private Response detail(Request request) {
        NonProfitFacade.VolunteerOverview v = facade(request).volunteerOverview(request.id("id"));
        return Response.html(VolunteerView.render(request, v.volunteer(), v.skillNames(), v.assignments(),
                v.events(), v.totalHours(), v.canIssueCertificate()));
    }
}
