package nonprofit.controller;

import nonprofit.App;
import nonprofit.view.DashboardView;

/** Dashboard controller. */
public final class DashboardController {

    private final App app;

    public DashboardController(App app) {
        this.app = app;
    }

    public void register(Router router) {
        router.get("/", r -> Response.html(DashboardView.render(r, app.dashboard.summary())));
    }
}
