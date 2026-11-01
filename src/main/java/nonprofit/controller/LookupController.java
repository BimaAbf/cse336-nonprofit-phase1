package nonprofit.controller;

import nonprofit.App;
import nonprofit.model.LookupItem;
import nonprofit.view.Layout;
import nonprofit.view.LookupView;

/** Lookup tables (donation types, skills, ...). */
public class LookupController implements Controller {
    private App app;

    public LookupController(App app) {
        this.app = app;
    }

    public Response handle(Request r) {
        String a = r.action();
        if (a.equals("")) {
            return Response.page(Layout.page("Lookups", LookupView.index()));
        }
        if (a.equals("table")) {
            String name = r.get("name");
            return Response.page(Layout.page(name, LookupView.table(name, app.lookups.items(name))));
        }
        String table = r.get("name");
        if (a.equals("add")) {
            app.lookups.add(table, r.get("code"), r.get("label"), r.get("extra"));
        } else if (a.equals("update")) {
            LookupItem i = app.store.lookups.get(r.id("id"));
            i.name = r.get("label");
            i.extra = r.get("extra");
            i.active = r.flag("active");
            app.lookups.update(i);
        } else if (a.equals("delete")) {
            app.lookups.delete(r.id("id"));
        } else {
            return Response.notFound("Unknown page " + r.path);
        }
        return Response.redirect("/lookups/table?name=" + table);
    }
}
