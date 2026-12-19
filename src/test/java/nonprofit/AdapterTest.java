package nonprofit;

import java.math.BigDecimal;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.adapter.classes.NilePayAdapter;
import nonprofit.patterns.adapter.classes.NilePaySdk;
import nonprofit.patterns.adapter.classes.PaymentGateways;
import nonprofit.patterns.adapter.classes.PaymentResult;
import nonprofit.patterns.adapter.classes.PyramidCardAdapter;
import nonprofit.patterns.adapter.classes.PyramidCardApi;
import nonprofit.patterns.adapter.interfaces.PaymentGateway;
import nonprofit.patterns.factory.classes.OnlineDonationMethod;
import nonprofit.patterns.singleton.classes.Configuration;

/**
 * Adapter: two payment vendors with their own interfaces (the Adaptees) are wrapped so that our
 * code only sees PaymentGateway (the Target).
 */
public class AdapterTest extends WebTestCase {

    private Donation cardGift(String amount) {
        Donation gift = new Donation();
        gift.setDonorId(1);
        gift.setAmount(new BigDecimal(amount));
        gift.setDonationTypeId(lookupId(LookupTable.DONATION_TYPES, "general"));
        gift.setPaymentMethodId(lookupId(LookupTable.PAYMENT_METHODS, "card"));
        return gift;
    }

    public void testBothPaymentAdaptersImplementTheSameTarget() {
        List<PaymentGateway> gateways = List.of(new NilePayAdapter(new NilePaySdk(), "M-1"),
                new PyramidCardAdapter(new PyramidCardApi("key")));
        for (PaymentGateway gateway : gateways) {
            PaymentResult ok = gateway.charge(new BigDecimal("250.50"), "EGP", "test");
            assertTrue(gateway.name(), ok.approved());
            assertFalse(ok.transactionId().isEmpty());
            PaymentResult tooBig = gateway.charge(new BigDecimal("200000"), "EGP", "test");
            assertFalse(gateway.name(), tooBig.approved());
            assertTrue(tooBig.message().contains("limit"));
        }
    }

    public void testNilePayAdapterConvertsPoundsToPiasters() {
        NilePaySdk recording = new NilePaySdk() {
            @Override
            public nonprofit.patterns.adapter.classes.NilePayResponse authorize(String merchant, long piasters,
                                                                     String currency, String memo) {
                assertEquals("M-7", merchant);
                assertEquals(25_050L, piasters);
                return super.authorize(merchant, piasters, currency, memo);
            }
        };
        assertTrue(new NilePayAdapter(recording, "M-7").charge(new BigDecimal("250.5"), "EGP", "x").approved());
        // exactly at the vendor's limit is accepted, one piaster more is not
        assertTrue(new NilePayAdapter(new NilePaySdk(), "M").charge(new BigDecimal("100000.00"), "EGP", "x").approved());
        assertFalse(new NilePayAdapter(new NilePaySdk(), "M").charge(new BigDecimal("100000.01"), "EGP", "x").approved());
    }

    public void testTheClientDoesNotKnowWhichVendorCharges() {
        PaymentGateways gateways = new PaymentGateways();
        assertTrue(new OnlineDonationMethod(gateways.get("nilepay")).process(cardGift("100")).reference().startsWith("NP-SIM-"));
        assertTrue(new OnlineDonationMethod(gateways.get("pyramid")).process(cardGift("100")).reference().startsWith("PYR-SIM-"));
    }

    public void testTheSettingSwitchesGatewayWithoutRestarting() {
        assertEquals("NilePay", app.donations.paymentGatewayName());
        assertTrue(app.donations.record(cardGift("300")).getReference().startsWith("NP-SIM-"));
        Configuration.getInstance().set("payment.gateway", "pyramid");
        assertEquals("Pyramid Card", app.donations.paymentGatewayName());
        Donation gift = app.donations.record(cardGift("300"));
        assertEquals("Received", gift.getStatus());
        assertTrue(gift.getReference().startsWith("PYR-SIM-"));
        Configuration.getInstance().set("payment.gateway", "paypal");
        try {
            app.donations.record(cardGift("300"));
            fail("an unknown gateway must be rejected");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().contains("paypal"));
        }
    }

    public void testADeclinedCardIsNotRecorded() {
        int before = app.store.donations().all().size();
        try {
            app.donations.record(cardGift("150000"));
            fail("NilePay declines over 100,000 EGP");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().contains("declined by NilePay"));
        }
        assertEquals(before, app.store.donations().all().size());
    }

}
