package nonprofit;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import nonprofit.core.DomainException;
import nonprofit.core.ValidationException;
import nonprofit.model.Donation;
import nonprofit.model.LookupItem;
import nonprofit.model.Message;
import nonprofit.model.Recipient;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.factory.channel.Channel;
import nonprofit.patterns.factory.channel.ChannelFactory;
import nonprofit.patterns.factory.channel.EmailChannel;
import nonprofit.patterns.factory.channel.SmsChannel;
import nonprofit.patterns.factory.donation.ChequeDonationMethod;
import nonprofit.patterns.factory.donation.DonationMethodFactory;
import nonprofit.patterns.factory.donation.InKindDonationMethod;
import nonprofit.patterns.factory.donation.OfflineDonationMethod;
import nonprofit.patterns.factory.donation.OnlineDonationMethod;
import nonprofit.patterns.adapter.payment.PaymentGateways;
import nonprofit.patterns.adapter.social.FacebookPageAdapter;
import nonprofit.patterns.singleton.Configuration;

/** Factory: objects are created from configuration keys, never by naming concrete classes. */
public class FactoryTest extends AppTestCase {

    public void testDonationMethodFactoryBuildsTheProductForEachProcessor() {
        DonationMethodFactory factory = new DonationMethodFactory();
        assertTrue(factory.create("online") instanceof OnlineDonationMethod);
        assertTrue(factory.create("cheque") instanceof ChequeDonationMethod);
        assertTrue(factory.create("in_kind") instanceof InKindDonationMethod);
        try {
            factory.create("bitcoin");
            fail("unknown processor must be rejected");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().contains("bitcoin"));
        }
    }

    public void testEveryProcessorOfferedOnTheLookupPageHasAProduct() {
        DonationMethodFactory factory = new DonationMethodFactory();
        for (String processor : LookupTable.PAYMENT_METHODS.extraChoices().keySet()) {
            assertNotNull(processor, factory.create(processor));
        }
    }

    public void testTheFactoryIsConfigurationDriven() {
        Configuration.getInstance().set("factory.donation.online", "OfflineDonationMethod");
        assertTrue(new DonationMethodFactory().create("online") instanceof OfflineDonationMethod);
    }

    public void testProductsValidateAndProcessDifferently() {
        Donation gift = new Donation();
        gift.setAmount(new BigDecimal("100"));
        assertEquals(List.of("Cheque number is required."), new ChequeDonationMethod().validate(gift));
        assertEquals(List.of("Describe the donated goods."), new InKindDonationMethod().validate(gift));
        assertTrue(new OnlineDonationMethod(new PaymentGateways().current()).process(gift).reference().startsWith("NP-SIM-"));
        gift.setReference("CHQ-1");
        assertEquals("Pledged", new ChequeDonationMethod().process(gift).status());
    }

    public void testThePaymentMethodRowDecidesWhichProductProcessesTheGift() {
        long general = lookupId(LookupTable.DONATION_TYPES, "general");
        Donation byCheque = new Donation();
        byCheque.setDonorId(1);
        byCheque.setAmount(new BigDecimal("2000"));
        byCheque.setDonationTypeId(general);
        byCheque.setPaymentMethodId(lookupId(LookupTable.PAYMENT_METHODS, "cheque"));
        try {
            app.donations.record(byCheque);
            fail("a cheque without a number must be rejected");
        } catch (ValidationException expected) {
            assertEquals(List.of("Cheque number is required."), expected.errors());
        }
        byCheque.setReference("CHQ-99");
        assertEquals("Pledged", app.donations.record(byCheque).getStatus());

        // The admin maps "cheque" to the offline processor on the look-up page: no code change.
        LookupItem row = app.store.lookupByCode(LookupTable.PAYMENT_METHODS, "cheque");
        row.setExtra("offline");
        app.store.lookup(LookupTable.PAYMENT_METHODS).update(row);
        Donation again = new Donation();
        again.setDonorId(1);
        again.setAmount(new BigDecimal("2000"));
        again.setDonationTypeId(general);
        again.setPaymentMethodId(row.getId());
        assertEquals("Received", app.donations.record(again).getStatus());
    }

    public void testChannelFactoryBuildsChannelsFromCodes() {
        ChannelFactory factory = new ChannelFactory(app.outbox);
        assertTrue(factory.create("email") instanceof EmailChannel);
        assertTrue(factory.create("sms") instanceof SmsChannel);
        assertTrue(factory.create("facebook") instanceof FacebookPageAdapter);
        assertEquals("x", factory.create("x").code());
        assertFalse(factory.supports("pigeon"));
        try {
            factory.create("pigeon");
            fail("unknown channel must be rejected");
        } catch (DomainException expected) {
            assertTrue(expected.getMessage().contains("pigeon"));
        }
    }

    public void testEverySeededChannelCodeHasAProduct() {
        ChannelFactory factory = new ChannelFactory(app.outbox);
        for (LookupItem channel : app.store.lookupItems(LookupTable.COMMUNICATION_CHANNELS)) {
            assertTrue(channel.getCode(), factory.supports(channel.getCode()));
        }
    }

    public void testChannelsWriteToTheOutboxAndCheckAddresses() {
        ChannelFactory factory = new ChannelFactory(app.outbox);
        assertTrue(factory.create("email").send("a@example.com", "Hello", "Body").ok());
        assertFalse(factory.create("email").send("not-an-email", "Hello", "Body").ok());
        Channel.DeliveryResult sms = factory.create("sms").send("+20 100 000 0101", "", "x".repeat(200));
        assertTrue(sms.ok());
        assertEquals("2 SMS segment(s)", sms.detail());
        assertTrue(app.outbox.tail(1).get(0).contains("segments=2"));
    }

    public void testAnInactiveChannelInTheLookupTableIsSkipped() {
        LookupItem sms = app.store.lookupByCode(LookupTable.COMMUNICATION_CHANNELS, "sms");
        sms.setActive(false);
        app.store.lookup(LookupTable.COMMUNICATION_CHANNELS).update(sms);
        Recipient person = new Recipient("beneficiary", 1, "B", "", "+20 100 000 0300", "ar", Set.of("sms"), "sms");
        List<Message> log = app.communication.send(person, "announcement", "Hi", "Text", false, Map.of());
        assertEquals("channel_inactive", log.get(0).getStatus());
    }
}
