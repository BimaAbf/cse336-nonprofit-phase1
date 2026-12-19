package nonprofit.controller;

import nonprofit.patterns.facade.interfaces.NonProfitFacade;
import nonprofit.view.DashboardView;

/** Dashboard controller. */
public final class DashboardController {

    private final FacadeSource facades;

    public DashboardController(FacadeSource facades) {
        this.facades = facades;
    }

    private NonProfitFacade facade(Request request) {
        return facades.forRequest(request);
    }

    public void register(Router router) {
        router.get("/", r -> Response.html(DashboardView.render(r, facade(r).dashboard())));
    }
}
