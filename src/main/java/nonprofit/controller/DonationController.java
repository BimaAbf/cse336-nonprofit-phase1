package nonprofit.controller;

import nonprofit.App;
import nonprofit.core.Money;
import nonprofit.model.Donation;
import nonprofit.view.DonationView;
import nonprofit.view.Layout;

/** Donation module. */
public class DonationController implements Controller {
    private App app;

    public DonationController(App app) {
        this.app = app;
    }

    public Response handle(Request r) {
        String a = r.action();
        if (a.equals("")) {
            return Response.page(Layout.page("Donations", DonationView.list(app.store.donations.all(), app.store)));
        }
        if (a.equals("new")) {
            return Response.page(Layout.page("New donation", DonationView.form(app.store.donors.all(),
                    app.lookups.active("donation_types"), app.lookups.active("payment_methods"))));
        }
        if (a.equals("save")) {
            app.donations.record(read(r));
            return Response.redirect("/donations");
        }
        if (a.equals("received")) {
            app.donations.markReceived(r.id("id"));
            return Response.redirect("/donations");
        }
        if (a.equals("receipt")) {
            Donation d = app.store.donations.get(r.id("id"));
            String body = DonationView.receipt(d, app.store.donors.get(d.donorId), app.donations.deductible(d));
            return Response.page(Layout.page("Receipt " + d.receiptNo, body));
        }
        return Response.notFound("Unknown page " + r.path);
    }

    private Donation read(Request r) {
        Donation d = new Donation();
        d.donorId = r.id("donorId");
        d.amount = Money.parse(r.get("amount"));
        d.donationType = r.get("donationType");
        d.paymentMethod = r.get("paymentMethod");
        d.reference = r.get("reference");
        d.benefitValue = Money.parse(r.get("benefitValue"));
        if (!r.get("date").equals("")) {
            d.date = r.date("date");
        }
        return d;
    }
}
