package nonprofit.controller;

import nonprofit.App;
import nonprofit.view.Layout;

/** Shared list/new/edit/save/delete flow; subclasses fill in the details. */
public abstract class CrudController implements Controller {
    protected App app;

    public CrudController(App app) {
        this.app = app;
    }

    protected abstract String base();

    protected abstract String title();

    protected abstract String listPage();

    protected abstract String formPage(long id);

    protected abstract void save(Request r);

    protected abstract void remove(long id);

    /** Extra pages such as /view; return null when the action is unknown. */
    protected Response other(Request r) {
        return null;
    }

    public Response handle(Request r) {
        String a = r.action();
        if (a.equals("")) {
            return Response.page(Layout.page(title(), listPage()));
        }
        if (a.equals("new")) {
            return Response.page(Layout.page("New", formPage(0)));
        }
        if (a.equals("edit")) {
            return Response.page(Layout.page("Edit", formPage(r.id("id"))));
        }
        if (a.equals("save")) {
            save(r);
            return Response.redirect(base());
        }
        if (a.equals("delete")) {
            remove(r.id("id"));
            return Response.redirect(base());
        }
        Response o = other(r);
        if (o == null) {
            return Response.notFound("Unknown page " + r.path);
        }
        return o;
    }
}
