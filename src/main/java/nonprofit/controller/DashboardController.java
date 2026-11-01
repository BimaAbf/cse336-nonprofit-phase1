package nonprofit.controller;

import nonprofit.App;
import nonprofit.view.DashboardView;
import nonprofit.view.Layout;

/** Home page with the key numbers. */
public class DashboardController implements Controller {
    private App app;

    public DashboardController(App app) {
        this.app = app;
    }

    public Response handle(Request r) {
        if (!r.path.equals("/")) {
            return Response.notFound("No page at " + r.path);
        }
        return Response.page(Layout.page("Dashboard", DashboardView.page(app.dashboard)));
    }
}
