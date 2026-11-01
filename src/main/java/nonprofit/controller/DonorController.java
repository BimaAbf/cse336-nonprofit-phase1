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

    protected String formPage(long id) {
        Donor d = new Donor();
        if (id > 0) {
            d = app.store.donors.get(id);
        }
        return DonorView.form(d);
    }

    protected void save(Request r) {
        Donor d = new Donor();
        d.id = r.optId("id");
        d.fullName = r.get("fullName");
        d.donorType = r.get("donorType");
        d.email = r.get("email");
        d.phone = r.get("phone");
        d.language = r.get("language");
        d.consentEmail = r.flag("consentEmail");
        d.consentSms = r.flag("consentSms");
        if (d.fullName.equals("")) {
            throw new DomainException("Name is required");
        }
        if (d.id == 0) {
            app.store.donors.add(d);
        } else {
            app.store.donors.update(d);
        }
    }

    protected void remove(long id) {
        app.store.donors.delete(id);
    }

    protected Response other(Request r) {
        if (!r.action().equals("view")) {
            return null;
        }
        Donor d = app.store.donors.get(r.id("id"));
        List<Donation> list = app.donations.forDonor(d.id);
        BigDecimal total = Money.ZERO;
        for (int i = 0; i < list.size(); i++) {
            total = total.add(app.donations.deductible(list.get(i)));
        }
        return Response.page(Layout.page(d.fullName, DonorView.detail(d, list, total)));
    }
}
