package nonprofit.controller;

import nonprofit.patterns.facade.interfaces.NonProfitFacade;
import nonprofit.view.BeneficiaryViews;

/** Beneficiary Management controller: beneficiary page, distributions and impact summary. */
public final class BeneficiaryController {

    private final FacadeSource facades;

    public BeneficiaryController(FacadeSource facades) {
        this.facades = facades;
    }

    private NonProfitFacade facade(Request request) {
        return facades.forRequest(request);
    }

    public void register(Router router) {
        router.get("/beneficiaries/{id}", this::detail);
        router.post("/beneficiaries/{id}/distributions", r -> {
            facade(r).recordDistribution(r.id("id"), r.param("item"), r.param("quantity"), r.param("unit_value"));
            return Response.redirect("/beneficiaries/" + r.id("id"),
                    "Distribution recorded; the beneficiary was notified.", "success");
        });
        router.get("/impact", r -> Response.html(BeneficiaryViews.impact(r, facade(r).impactByNeed())));
    }

    private Response detail(Request request) {
        NonProfitFacade.BeneficiaryOverview b = facade(request).beneficiaryOverview(request.id("id"));
        return Response.html(BeneficiaryViews.detail(request, b.beneficiary(), b.needCategory(), b.distributions()));
    }
}
