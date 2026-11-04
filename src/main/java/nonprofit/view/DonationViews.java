package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nonprofit.controller.Request;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.LookupItem;
import nonprofit.model.service.DonationService.Receipt;
import nonprofit.model.service.DonationService.TaxStatement;
import nonprofit.patterns.singleton.Configuration;
import nonprofit.patterns.strategy.tax.Deduction;

/** Donation pages: list, record form, donor page, printable receipt and annual statement. */
public final class DonationViews {

    /** Names used to show donations: donor, donation type and payment method by id. */
    public record Names(Map<Long, String> donors, Map<Long, String> types, Map<Long, String> methods) {
    }

    private DonationViews() {
    }

    public static String list(Request request, List<Donation> donations, Names names) {
        String rows = Html.rows(donations, d -> "<tr><td style=\"white-space:nowrap\">" + d.getDonationDate()
                + "</td><td><a href=\"/donors/" + d.getDonorId() + "\">" + esc(names.donors().get(d.getDonorId()))
                + "</a></td><td>" + esc(names.types().get(d.getDonationTypeId())) + "</td><td>"
                + esc(names.methods().get(d.getPaymentMethodId())) + "</td><td class=\"num\">" + Html.money(d.getAmount())
                + "</td><td>" + Html.badge(d.getStatus()) + "</td><td class=\"hint\">" + esc(d.getReference())
                + "</td><td style=\"white-space:nowrap\">" + actions(d) + " "
                + Html.postButton("/donations/" + d.getId() + "/delete", "Delete", "small danger", "Delete this donation?")
                + "</td></tr>", 8, "No donations yet.");
        return Layout.page(request, "Donations", """
                <h1>Donations</h1>
                <p class="subtitle">%d donation(s). Pledges and cheques stay "Pledged" until marked as received.</p>
                <div class="toolbar"><a class="btn" href="/donations/new">Record a donation</a></div>
                <div class="table-wrap"><table>
                <tr><th>Date</th><th>Donor</th><th>Type</th><th>Method</th><th class="num">Amount</th><th>Status</th><th>Reference</th><th></th></tr>
                %s
                </table></div>
                """.formatted(donations.size(), rows));
    }

    private static String actions(Donation d) {
        return d.isReceived()
                ? "<a class=\"btn small secondary\" href=\"/donations/" + d.getId() + "/receipt\">Receipt</a>"
                : Html.postButton("/donations/" + d.getId() + "/receive", "Mark received", "small", "");
    }

    public static String form(Request request, List<Donor> donors, List<LookupItem> types,
                              List<LookupItem> methods, String selectedDonor) {
        String donorOptions = donors.stream().map(d -> "<option value=\"" + d.getId() + "\""
                + (String.valueOf(d.getId()).equals(selectedDonor) ? " selected" : "") + ">"
                + esc(d.getFullName()) + "</option>").collect(Collectors.joining());
        String typeOptions = types.stream().map(t -> "<option value=\"" + t.getId() + "\">" + esc(t.getName())
                + " (" + esc(t.getExtra()) + ")</option>").collect(Collectors.joining());
        String methodOptions = methods.stream().map(m -> "<option value=\"" + m.getId() + "\">" + esc(m.getName())
                + " (processor: " + esc(m.getExtra()) + ")</option>").collect(Collectors.joining());
        return Layout.page(request, "Record a donation", """
                <h1>Record a donation</h1>
                <p class="subtitle"><a href="/donations">Back to donations</a></p>
                %s
                <div class="panel"><form method="post" action="/donations/new" class="stacked">
                  <label for="donor_id">Donor *</label>
                  <select id="donor_id" name="donor_id" required><option value="">-- choose --</option>%s</select>
                  <label for="amount">Amount (%s) * <span class="hint">for goods: their estimated value</span></label>
                  <input id="amount" type="text" name="amount" required>
                  <label for="donation_type_id">Donation type *</label>
                  <select id="donation_type_id" name="donation_type_id" required>%s</select>
                  <label for="payment_method_id">Payment method *</label>
                  <select id="payment_method_id" name="payment_method_id" required>%s</select>
                  <label for="donation_date">Date</label>
                  <input id="donation_date" type="date" name="donation_date">
                  <label for="reference">Reference <span class="hint">cheque number, or appraisal number for goods</span></label>
                  <input id="reference" type="text" name="reference">
                  <label for="in_kind_description">Goods donated <span class="hint">in-kind only</span></label>
                  <input id="in_kind_description" type="text" name="in_kind_description">
                  <label for="benefit_value">Value of benefit received by the donor <span class="hint">e.g. gala dinner, else 0</span></label>
                  <input id="benefit_value" type="text" name="benefit_value" value="0.00">
                  <label for="notes">Notes</label>
                  <textarea id="notes" name="notes"></textarea>
                  <p style="margin-top:18px"><button type="submit">Record donation</button></p>
                </form></div>
                """.formatted(Html.patternNote("Factory: the payment method's <em>processor</em> (look-up table) tells "
                        + "<code>DonationMethodFactory</code> which <code>DonationMethod</code> validates and processes "
                        + "this gift. Observer: a received gift publishes <code>DonationReceived</code>, which sends "
                        + "the thank-you message."), donorOptions, esc(Configuration.getInstance().currency()),
                typeOptions, methodOptions));
    }

    public static String donor(Request request, Donor donor, List<Donation> donations,
                               Map<Long, Deduction> deductions, Names names, int year) {
        String rows = Html.rows(donations, d -> "<tr><td>" + d.getDonationDate() + "</td><td>"
                + esc(names.types().get(d.getDonationTypeId())) + "</td><td>" + esc(names.methods().get(d.getPaymentMethodId()))
                + "</td><td class=\"num\">" + Html.money(d.getAmount()) + "</td><td>" + Html.badge(d.getStatus())
                + "</td><td class=\"num\">" + Html.money(deductions.get(d.getId()).deductible()) + "</td><td class=\"hint\">"
                + esc(deductions.get(d.getId()).explanation()) + "</td><td>" + actions(d) + "</td></tr>", 8, "No donations yet.");
        return Layout.page(request, donor.getFullName(), """
                <h1>%s</h1>
                <p class="subtitle">%s donor since %s</p>
                <div class="toolbar">
                  <a class="btn" href="/donations/new?donor_id=%d">Record a donation</a>
                  <a class="btn secondary" href="/donors/%d/tax-statement?year=%d">Tax statement %d</a>
                  <a class="btn secondary" href="/records/donors/%d/edit">Edit donor</a>
                </div>
                <div class="panel"><dl class="facts">
                  <dt>Email</dt><dd>%s</dd><dt>Mobile</dt><dd>%s</dd>
                  <dt>Language</dt><dd>%s</dd><dt>Preferred channel</dt><dd>%s</dd>
                  <dt>Consent</dt><dd>email: %s, SMS: %s, WhatsApp: %s</dd>
                </dl></div>
                <h2>Donations</h2>
                %s
                <div class="table-wrap"><table>
                <tr><th>Date</th><th>Type</th><th>Method</th><th class="num">Amount</th><th>Status</th><th class="num">Deductible</th><th>Rule applied</th><th></th></tr>
                %s
                </table></div>
                """.formatted(esc(donor.getFullName()), esc(capitalise(donor.getDonorType())),
                donor.getCreatedAt().toLocalDate(), donor.getId(), donor.getId(), year, year, donor.getId(),
                esc(dash(donor.getEmail())), esc(dash(donor.getPhone())),
                "ar".equals(donor.getPreferredLanguage()) ? "Arabic" : "English", esc(donor.getPreferredChannel()),
                yes(donor.isConsentEmail()), yes(donor.isConsentSms()), yes(donor.isConsentWhatsapp()),
                Html.patternNote("Strategy: the \"Deductible\" column is computed by the <code>TaxDeductionStrategy</code> "
                        + "chosen by the donation type's tax rule."), rows));
    }

    public static String receipt(Receipt r) {
        Donation d = r.donation();
        String reference = d.getReference().isBlank() ? "" : " (ref. " + esc(d.getReference()) + ")";
        String goods = d.getInKindDescription().isBlank() ? ""
                : "<tr><th>Goods</th><td>" + esc(d.getInKindDescription()) + "</td></tr>";
        return PrintLayout.page("Receipt " + d.getReceiptNo(), """
                <h2>Donation receipt %s</h2>
                <table>
                  <tr><th>Donor</th><td>%s</td></tr>
                  <tr><th>Date received</th><td>%s</td></tr>
                  <tr><th>Donation type</th><td>%s</td></tr>
                  <tr><th>Payment method</th><td>%s%s</td></tr>
                  %s
                  <tr><th>Amount</th><td>%s</td></tr>
                  <tr class="total"><td>Tax-deductible amount</td><td>%s</td></tr>
                </table>
                <p class="small">%s</p>
                <p>Thank you for supporting our community programmes.</p>
                """.formatted(esc(d.getReceiptNo()), esc(r.donor().getFullName()), d.getDonationDate(),
                esc(r.donationType().getName()), esc(r.paymentMethod().getName()), reference, goods,
                Html.money(d.getAmount()), Html.money(r.deduction().deductible()), esc(r.deduction().explanation())));
    }

    public static String taxStatement(TaxStatement s) {
        String rows = Html.rows(s.lines(), l -> "<tr><td>" + l.donation().getDonationDate() + "</td><td>"
                + esc(l.typeName()) + "</td><td class=\"num\">" + Html.money(l.donation().getAmount())
                + "</td><td class=\"num\">" + Html.money(l.deduction().deductible()) + "</td></tr>", 4,
                "No received donations in " + s.year() + ".");
        return PrintLayout.page("Tax statement " + s.year(), """
                <h2>Annual donation statement %d</h2>
                <p>Donor: <strong>%s</strong></p>
                <table>
                  <tr><th>Date</th><th>Type</th><th class="num">Amount</th><th class="num">Deductible</th></tr>
                  %s
                  <tr class="total"><td colspan="2">Total</td><td class="num">%s</td><td class="num">%s</td></tr>
                </table>
                <p class="small">Only donations with status "Received" are included. Deductible amounts follow each donation type's tax rule.</p>
                """.formatted(s.year(), esc(s.donor().getFullName()), rows, Html.money(s.total()),
                Html.money(s.totalDeductible())));
    }

    private static String yes(boolean value) {
        return value ? "yes" : "no";
    }

    private static String dash(String value) {
        return value.isBlank() ? "-" : value;
    }

    private static String capitalise(String value) {
        return value.isEmpty() ? value : Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
