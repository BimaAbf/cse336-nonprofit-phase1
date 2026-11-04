package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.List;

import nonprofit.controller.Request;
import nonprofit.model.Beneficiary;
import nonprofit.model.Distribution;
import nonprofit.model.service.BeneficiaryService.ImpactSummary;

/** Beneficiary page (with the distribution form) and the impact summary. */
public final class BeneficiaryViews {

    private BeneficiaryViews() {
    }

    public static String detail(Request request, Beneficiary b, String need, List<Distribution> distributions) {
        String rows = Html.rows(distributions, d -> "<tr><td>" + d.getDistributedOn() + "</td><td>" + esc(d.getItem())
                + "</td><td class=\"num\">" + d.getQuantity() + "</td><td class=\"num\">" + Html.money(d.getUnitValue())
                + "</td><td class=\"num\">" + Html.money(d.totalValue()) + "</td></tr>", 5, "Nothing distributed yet.");
        return Layout.page(request, b.getFullName(), """
                <h1>%s</h1>
                <p class="subtitle">%s - household of %d - %s</p>
                <div class="toolbar"><a class="btn secondary" href="/records/beneficiaries/%d/edit">Edit beneficiary</a></div>
                <div class="grid-2">
                  <div class="panel"><dl class="facts">
                    <dt>Mobile</dt><dd>%s</dd><dt>Language</dt><dd>%s</dd>
                    <dt>SMS consent</dt><dd>%s</dd><dt>Registered</dt><dd>%s</dd><dt>Notes</dt><dd>%s</dd>
                  </dl></div>
                  <form method="post" action="/beneficiaries/%d/distributions" class="stacked panel">
                    <strong>Record a distribution</strong>
                    %s
                    <label for="item">Item or service *</label><input id="item" type="text" name="item" required placeholder="Food box">
                    <label for="quantity">Quantity *</label><input id="quantity" type="number" name="quantity" min="1" value="1" required>
                    <label for="unit_value">Value per unit (EGP)</label><input id="unit_value" type="text" name="unit_value" value="0.00">
                    <p style="margin-top:12px"><button type="submit">Record</button></p>
                  </form>
                </div>
                <h2>Distributions received</h2>
                <div class="table-wrap"><table><tr><th>Date</th><th>Item</th><th class="num">Qty</th><th class="num">Unit value</th><th class="num">Total</th></tr>%s</table></div>
                """.formatted(esc(b.getFullName()), esc(need), b.getHouseholdSize(), esc(b.getDistrict()), b.getId(),
                esc(b.getPhone().isBlank() ? "-" : b.getPhone()), "ar".equals(b.getPreferredLanguage()) ? "Arabic" : "English",
                b.isConsentSms() ? "Yes" : "No", b.getRegisteredAt(), esc(b.getNotes().isBlank() ? "-" : b.getNotes()), b.getId(),
                Html.patternNote("Observer + Strategy + Decorator: <code>DistributionRecorded</code> triggers an SMS "
                        + "chosen by <code>BeneficiaryCommunicationStrategy</code>, translated by "
                        + "<code>ArabicTranslationDecorator</code>."), rows));
    }

    public static String impact(Request request, List<ImpactSummary> summaries) {
        String rows = Html.rows(summaries, s -> "<tr><td>" + esc(s.needCategory()) + "</td><td class=\"num\">"
                + s.households() + "</td><td class=\"num\">" + s.people() + "</td><td class=\"num\">" + s.distributions()
                + "</td><td class=\"num\">" + Html.money(s.value()) + "</td></tr>", 5, "No need categories.");
        return Layout.page(request, "Impact", """
                <h1>Programme impact</h1>
                <p class="subtitle">Households reached and aid distributed per need category.</p>
                <div class="table-wrap"><table>
                <tr><th>Need category</th><th class="num">Households</th><th class="num">People</th><th class="num">Distributions</th><th class="num">Aid value</th></tr>
                %s</table></div>
                """.formatted(rows));
    }
}
