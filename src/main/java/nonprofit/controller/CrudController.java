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
}
