package nonprofit.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import nonprofit.core.Money;
import nonprofit.patterns.facade.NonProfitFacade;
import nonprofit.model.Donation;
import nonprofit.model.Fields;
import nonprofit.model.repository.LookupTable;
import nonprofit.view.DocumentView;
import nonprofit.view.DonationViews;

/** Donation Management controller: donations, receipts, donor page and tax statements. */
public final class DonationController {

    private final FacadeSource facades;

    public DonationController(FacadeSource facades) {
        this.facades = facades;
    }

    private NonProfitFacade facade(Request request) {
        return facades.forRequest(request);
    }

    public void register(Router router) {
        router.get("/donations", r -> Response.html(DonationViews.list(r, facade(r).donations(r.param("q"), r.param("status")), names(r),
                r.param("q"), r.param("status"))));
        router.get("/donations/new", this::form);
        router.post("/donations/new", this::record);
        router.post("/donations/{id}/receive", r -> {
            facade(r).markDonationReceived(r.id("id"));
            return Response.redirectWithUndo(back(r), "Donation marked as received; thank-you sent.");
        });
        router.post("/donations/{id}/delete", r -> {
            facade(r).deleteDonation(r.id("id"));
            return Response.redirectWithUndo("/donations", "Donation deleted.");
        });
        router.get("/donations/{id}/receipt",
                r -> Response.html(DocumentView.render(facade(r).donationReceipt(r.id("id")), "/donations")));
        router.get("/donors/{id}", this::donor);
        router.get("/donors/{id}/tax-statement", r -> {
            int year = r.param("year").isBlank() ? LocalDate.now().getYear() : Integer.parseInt(r.param("year"));
            return Response.html(DocumentView.render(facade(r).taxStatement(r.id("id"), year),
                    "/donors/" + r.id("id")));
        });
    }

    private Response form(Request request) {
        NonProfitFacade facade = facade(request);
        return Response.html(DonationViews.form(request, facade.donorsByName(), facade.lookupOptions(LookupTable.DONATION_TYPES),
                facade.lookupOptions(LookupTable.PAYMENT_METHODS), request.param("donor_id"),
                facade.paymentGatewayName()));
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
        facade(request).recordDonation(donation);
        return Response.redirect("/donors/" + donation.getDonorId(),
                "Donation recorded with status '" + donation.getStatus() + "'. " + donation.getNotes(), "success");
    }

    private Response donor(Request request) {
        NonProfitFacade.DonorOverview d = facade(request).donorOverview(request.id("id"));
        return Response.html(DonationViews.donor(request, d.donor(), d.donations(), d.deductions(), names(request),
                LocalDate.now().getYear()));
    }

    private DonationViews.Names names(Request request) {
        NonProfitFacade.DonationNames n = facade(request).donationNames();
        return new DonationViews.Names(n.donors(), n.types(), n.methods());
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
