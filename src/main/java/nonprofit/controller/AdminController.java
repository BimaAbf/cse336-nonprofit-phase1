package nonprofit.controller;

import nonprofit.patterns.facade.NonProfitFacade;
import nonprofit.view.AuditView;
import nonprofit.view.SystemView;

/** Admin pages: the audit log and the system page (settings, data, factories, gateway). */
public final class AdminController {

    private final FacadeSource facades;

    public AdminController(FacadeSource facades) {
        this.facades = facades;
    }

    private NonProfitFacade facade(Request request) {
        return facades.forRequest(request);
    }

    public void register(Router router) {
        router.get("/admin/audit", r -> Response.html(AuditView.render(r,
                facade(r).auditLog(r.param("action"), r.param("q")), r.param("action"), r.param("q"))));
        router.get("/admin/system", r -> Response.html(SystemView.render(r, facade(r).systemOverview())));
        router.post("/admin/system/gateway", r -> {
            facade(r).choosePaymentGateway(r.param("gateway"));
            return Response.redirect("/admin/system", "Card gifts now go through the '" + r.param("gateway")
                    + "' gateway (until the next restart).", "success");
        });
    }
}
