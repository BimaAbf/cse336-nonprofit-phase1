package nonprofit.controller;

import nonprofit.App;
import nonprofit.view.HistoryView;

/** Admin page: the action history kept by the CommandInvoker, and the Undo action. */
public final class HistoryController {

    private final App app;

    public HistoryController(App app) {
        this.app = app;
    }

    public void register(Router router) {
        router.get("/admin/history", r -> Response.html(HistoryView.render(r, app.commands.history(),
                app.commands.nextUndo().orElse(""))));
        router.post("/history/undo", r -> {
            String undone = app.commands.undoLast();
            String back = r.referer().isBlank() ? "/admin/history" : r.referer();
            return Response.redirect(back, "Undone: " + undone + ".", "success");
        });
    }
}
