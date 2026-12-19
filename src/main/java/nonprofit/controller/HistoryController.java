package nonprofit.controller;

import nonprofit.patterns.facade.interfaces.NonProfitFacade;
import nonprofit.view.HistoryView;

/** Admin page: the action history (Command pattern), and the Undo action. */
public final class HistoryController {

    private final FacadeSource facades;

    public HistoryController(FacadeSource facades) {
        this.facades = facades;
    }

    private NonProfitFacade facade(Request request) {
        return facades.forRequest(request);
    }

    public void register(Router router) {
        router.get("/admin/history", r -> Response.html(HistoryView.render(r, facade(r).actionHistory(),
                facade(r).nextUndo().orElse(""))));
        router.post("/history/undo", r -> {
            String undone = facade(r).undoLastAction();
            String back = r.referer().isBlank() ? "/admin/history" : r.referer();
            return Response.redirect(back, "Undone: " + undone + ".", "success");
        });
    }
}
