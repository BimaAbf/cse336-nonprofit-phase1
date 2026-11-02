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
}
