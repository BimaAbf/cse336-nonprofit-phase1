package nonprofit;

import java.math.BigDecimal;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;
import nonprofit.model.Message;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.adapter.payment.NilePayAdapter;
import nonprofit.patterns.adapter.payment.PaymentGateway;
import nonprofit.patterns.adapter.payment.PaymentGateways;
import nonprofit.patterns.adapter.payment.PaymentResult;
import nonprofit.patterns.adapter.payment.PyramidCardAdapter;
import nonprofit.patterns.adapter.social.FacebookPageAdapter;
import nonprofit.patterns.adapter.social.XPostAdapter;
import nonprofit.patterns.factory.channel.Channel;
import nonprofit.patterns.factory.channel.ChannelFactory;
import nonprofit.patterns.factory.donation.OnlineDonationMethod;
import nonprofit.patterns.singleton.Configuration;
import nonprofit.vendor.payment.NilePaySdk;
import nonprofit.vendor.payment.PyramidCardApi;
import nonprofit.vendor.social.FacebookGraphClient;
import nonprofit.vendor.social.XApiClient;

/**
 * Adapter: vendor SDKs with their own interfaces (the Adaptees) are wrapped so that our code
 * only sees PaymentGateway and Channel (the Targets).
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
            public nonprofit.vendor.payment.NilePayResponse authorize(String merchant, long piasters,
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

    public void testSocialChannelsAreAdaptersBuiltByTheFactory() {
        ChannelFactory factory = new ChannelFactory(app.outbox);
        Channel facebook = factory.create("facebook");
        Channel x = factory.create("x");
        assertTrue(facebook instanceof FacebookPageAdapter);
        assertTrue(x instanceof XPostAdapter);
        Channel.DeliveryResult posted = facebook.send("@NourFoundation", "", "Food drive on Friday.");
        assertTrue(posted.ok());
        assertTrue(posted.detail().contains("NourFoundationSim_"));
        assertTrue(app.outbox.tail(1).get(0).contains("post_id=NourFoundationSim_"));
        assertFalse(facebook.send("@NourFoundation", "", " ").ok());
    }

    public void testFacebookAdapterReportsVendorErrors() {
        Channel noToken = new FacebookPageAdapter("facebook", app.outbox, new FacebookGraphClient(), "Page", "");
        Channel.DeliveryResult result = noToken.send("@Page", "", "Hello");
        assertFalse(result.ok());
        assertTrue(result.detail().startsWith("OAuthException"));
    }

    public void testXAdapterShortensLongPostsAndKeepsTheSignature() {
        XApiClient client = new XApiClient("token");
        Channel x = new XPostAdapter("x", app.outbox, client);
        String body = "a".repeat(400) + "\n\n- Nour Community Foundation";
        Channel.DeliveryResult result = x.send("@NourFoundation", "", body);
        assertTrue(result.detail(), result.ok());
        assertTrue(result.detail().contains("shortened to 280"));
        assertEquals(1, client.postCount());
        String line = app.outbox.tail(1).get(0);
        assertTrue(line.contains("...\\n\\n- Nour Community Foundation"));
        // the vendor's exception becomes a failed delivery, not a crash
        Channel.DeliveryResult unauthorised = new XPostAdapter("x", app.outbox, new XApiClient("")).send("@N", "", "Hi");
        assertFalse(unauthorised.ok());
        assertTrue(unauthorised.detail().startsWith("X API 401"));
    }

    public void testTheSocialPostPageGoesThroughBothAdapters() throws Exception {
        List<Message> log = app.communication.postSocial(List.of("facebook", "x"), "b".repeat(300));
        assertEquals(2, log.size());
        assertTrue(log.stream().allMatch(Message::isSent));
        String page = get("/communication").body();
        assertTrue(page.contains("FacebookPageAdapter"));
        assertTrue(get("/donations/new").body().contains("NilePay"));
    }
}
