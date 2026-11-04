package nonprofit.controller;

import nonprofit.App;
import nonprofit.model.Beneficiary;
import nonprofit.model.repository.LookupTable;
import nonprofit.view.BeneficiaryViews;

/** Beneficiary Management controller: beneficiary page, distributions and impact summary. */
public final class BeneficiaryController {

    private final App app;

    public BeneficiaryController(App app) {
        this.app = app;
    }

    public void register(Router router) {
        router.get("/beneficiaries/{id}", this::detail);
        router.post("/beneficiaries/{id}/distributions", r -> {
            app.beneficiaries.recordDistribution(r.id("id"), r.param("item"), r.param("quantity"), r.param("unit_value"));
            return Response.redirect("/beneficiaries/" + r.id("id"),
                    "Distribution recorded; the beneficiary was notified.", "success");
        });
        router.get("/impact", r -> Response.html(BeneficiaryViews.impact(r, app.beneficiaries.impactByNeed())));
    }

    private Response detail(Request request) {
        long id = request.id("id");
        Beneficiary beneficiary = app.store.beneficiaries().get(id);
        String need = app.store.lookupNames(LookupTable.NEED_CATEGORIES).getOrDefault(beneficiary.getNeedCategoryId(), "");
        return Response.html(BeneficiaryViews.detail(request, beneficiary, need, app.beneficiaries.distributionsFor(id)));
    }
}
