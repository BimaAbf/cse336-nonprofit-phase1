package nonprofit.controller;

import nonprofit.App;
import nonprofit.core.DomainException;
import nonprofit.core.Money;
import nonprofit.model.Beneficiary;
import nonprofit.view.BeneficiaryView;
import nonprofit.view.Layout;

/** Beneficiary module: records, distributions and the impact report. */
public class BeneficiaryController extends CrudController {
    public BeneficiaryController(App app) {
        super(app);
    }

    protected String base() {
        return "/beneficiaries";
    }

    protected String title() {
        return "Beneficiaries";
    }

    protected String listPage() {
        return BeneficiaryView.list(app.store.beneficiaries.all());
    }

    protected String formPage(long id) {
        Beneficiary b = new Beneficiary();
        if (id > 0) {
            b = app.store.beneficiaries.get(id);
        }
        return BeneficiaryView.form(b, app.lookups.active("need_categories"));
    }

    protected void save(Request r) {
        Beneficiary b = new Beneficiary();
        b.id = r.optId("id");
        b.fullName = r.get("fullName");
        b.phone = r.get("phone");
        b.needCategory = r.get("needCategory");
        b.householdSize = r.num("householdSize", 1);
        b.language = r.get("language");
        b.consentSms = r.flag("consentSms");
        if (b.fullName.equals("")) {
            throw new DomainException("Name is required");
        }
        if (b.id == 0) {
            app.store.beneficiaries.add(b);
        } else {
            app.store.beneficiaries.update(b);
        }
    }

    protected void remove(long id) {
        app.store.beneficiaries.delete(id);
    }

    protected Response other(Request r) {
        String a = r.action();
        if (a.equals("impact")) {
            return Response.page(Layout.page("Impact", BeneficiaryView.impact(app.beneficiaries.impact())));
        }
        if (a.equals("distribute")) {
            app.beneficiaries.distribute(r.id("id"), r.get("item"), r.num("quantity", 1), Money.parse(r.get("unitValue")));
            return Response.redirect("/beneficiaries/view?id=" + r.id("id"));
        }
        if (a.equals("view")) {
            Beneficiary b = app.store.beneficiaries.get(r.id("id"));
            return Response.page(Layout.page(b.fullName, BeneficiaryView.detail(b, app.beneficiaries.forBeneficiary(b.id))));
        }
        return null;
    }
}
