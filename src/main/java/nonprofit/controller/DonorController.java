package nonprofit.controller;

import java.math.BigDecimal;
import java.util.List;
import nonprofit.App;
import nonprofit.core.DomainException;
import nonprofit.core.Money;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.view.DonorView;
import nonprofit.view.Layout;

/** Donor module. */
public class DonorController extends CrudController {
    public DonorController(App app) {
        super(app);
    }

    protected String base() {
        return "/donors";
    }

    protected String title() {
        return "Donors";
    }

    protected String listPage() {
        return DonorView.list(app.store.donors.all());
    }
}
