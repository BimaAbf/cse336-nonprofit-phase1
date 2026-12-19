package nonprofit.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nonprofit.App;
import nonprofit.core.Money;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.Fields;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.command.DeleteDonationCommand;
import nonprofit.patterns.command.MarkDonationReceivedCommand;
import nonprofit.patterns.strategy.tax.Deduction;
import nonprofit.view.DocumentView;
import nonprofit.view.DonationViews;

/** Donation Management controller: donations, receipts, donor page and tax statements. */
public final class DonationController {

    private final App app;

    public DonationController(App app) {
        this.app = app;
    }

    public void register(Router router) {
        router.get("/donations", r -> Response.html(DonationViews.list(r, app.donations.list(), names())));
        router.get("/donations/new", this::form);
        router.post("/donations/new", this::record);
        router.post("/donations/{id}/receive", r -> {
            app.commands.run(new MarkDonationReceivedCommand(app.donations, r.id("id")));
            return Response.redirectWithUndo(back(r), "Donation marked as received; thank-you sent.");
        });
        router.post("/donations/{id}/delete", r -> {
            app.commands.run(new DeleteDonationCommand(app.donations, r.id("id")));
            return Response.redirectWithUndo("/donations", "Donation deleted.");
        });
        router.get("/donations/{id}/receipt",
                r -> Response.html(DocumentView.render(app.documents.receipt(r.id("id")), "/donations")));
        router.get("/donors/{id}", this::donor);
        router.get("/donors/{id}/tax-statement", r -> {
            int year = r.param("year").isBlank() ? LocalDate.now().getYear() : Integer.parseInt(r.param("year"));
            return Response.html(DocumentView.render(app.documents.taxStatement(r.id("id"), year),
                    "/donors/" + r.id("id")));
        });
    }

    private Response form(Request request) {
        List<Donor> donors = app.store.donors().all(Comparator.comparing(Donor::getFullName));
        return Response.html(DonationViews.form(request, donors, app.lookups.options(LookupTable.DONATION_TYPES),
                app.lookups.options(LookupTable.PAYMENT_METHODS), request.param("donor_id"),
                app.donations.paymentGatewayName()));
    }

    private Response record(Request request) {
        Donation donation = new Donation();
        donation.setDonorId(Fields.id(request.param("donor_id")));
        donation.setAmount(Money.of(request.param("amount")));
        donation.setDonationTypeId(Fields.id(request.param("donation_type_id")));
        donation.setPaymentMethodId(Fields.id(request.param("payment_method_id")));
        donation.setDonationDate(date(request.param("donation_date")));
        donation.setReference(request.param("reference"));
        donation.setInKindDescription(request.param("in_kind_description"));
        donation.setBenefitValue(Money.of(request.param("benefit_value")));
        donation.setNotes(request.param("notes"));
        app.donations.record(donation);
        return Response.redirect("/donors/" + donation.getDonorId(),
                "Donation recorded with status '" + donation.getStatus() + "'. " + donation.getNotes(), "success");
    }

    private Response donor(Request request) {
        long id = request.id("id");
        Donor donor = app.store.donors().get(id);
        List<Donation> donations = app.donations.forDonor(id);
        Map<Long, Deduction> deductions = new HashMap<>();
        donations.forEach(d -> deductions.put(d.getId(), app.donations.deductionFor(d)));
        return Response.html(DonationViews.donor(request, donor, donations, deductions, names(), LocalDate.now().getYear()));
    }

    private DonationViews.Names names() {
        return new DonationViews.Names(
                app.store.donors().all().stream().collect(Collectors.toMap(Donor::getId, Donor::getFullName)),
                app.store.lookupNames(LookupTable.DONATION_TYPES), app.store.lookupNames(LookupTable.PAYMENT_METHODS));
    }

    private static LocalDate date(String text) {
        if (text.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("'" + text + "' is not a date (use YYYY-MM-DD)");
        }
    }

    private static String back(Request request) {
        return request.referer().isBlank() ? "/donations" : request.referer();
    }
}
