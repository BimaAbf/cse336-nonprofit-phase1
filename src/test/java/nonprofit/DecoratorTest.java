package nonprofit;

import java.util.List;
import java.util.Map;
import java.util.Set;

import nonprofit.model.Message;
import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.ArabicTranslationDecorator;
import nonprofit.patterns.decorator.BrandingDecorator;
import nonprofit.patterns.decorator.RenderedMessage;
import nonprofit.patterns.decorator.SignatureDecorator;
import nonprofit.patterns.decorator.TextMessage;
import nonprofit.patterns.decorator.TrackingDecorator;
import nonprofit.patterns.decorator.UnsubscribeFooterDecorator;

/** Decorator: message extras are stacked at run time; each wrapper adds one responsibility. */
public class DecoratorTest extends AppTestCase {

    private static TextMessage thankYou() {
        return new TextMessage("thank_you", "Thank you", "Dear Mona, thanks for 500.00 EGP.",
                Map.of("name", "Mona", "amount", "500.00 EGP"));
    }

    public void testThePlainMessageHasNoExtras() {
        RenderedMessage rendered = thankYou().render();
        assertEquals("Thank you", rendered.subject());
        assertTrue(rendered.decorators().isEmpty());
    }

    public void testDecoratorsStackInTheOrderTheyWrap() {
        RenderedMessage rendered = new TrackingDecorator(new SignatureDecorator(new BrandingDecorator(thankYou()), "Team"))
                .render();
        assertTrue(rendered.subject().startsWith("[Nour Community Foundation]"));
        assertTrue("branding header first", rendered.body().startsWith("Nour Community Foundation"));
        assertTrue(rendered.body().contains("With gratitude,\nTeam"));
        assertTrue("tracking link last", rendered.body().endsWith("/m/" + rendered.meta("tracking_id")));
        assertEquals(List.of("BrandingDecorator", "SignatureDecorator", "TrackingDecorator"), rendered.decorators());
    }

    public void testADecoratorCanWrapAnyMessageIncludingAnotherDecorator() {
        UnsubscribeFooterDecorator twice = new UnsubscribeFooterDecorator(new UnsubscribeFooterDecorator(thankYou()));
        assertEquals(2, twice.render().body().split("reply STOP", -1).length - 1);
        assertEquals("the wrapper forwards topic() to the wrapped message", "thank_you", twice.topic());
    }

    public void testArabicDecoratorUsesTheReviewedTemplateForKnownTopics() {
        RenderedMessage rendered = new ArabicTranslationDecorator(thankYou()).render();
        assertTrue(rendered.body().startsWith("عزيزنا Mona"));
        assertTrue("English kept below the Arabic", rendered.body().contains("Dear Mona"));
        assertEquals("full", rendered.meta("translation"));
    }

    public void testArabicDecoratorMarksFreeTextAsPartial() {
        RenderedMessage rendered = new ArabicTranslationDecorator(
                new TextMessage("announcement", "News", "Free text", Map.of())).render();
        assertEquals("partial", rendered.meta("translation"));
    }

    public void testStrategiesChooseDifferentDecoratorStacks() {
        Recipient donor = new Recipient("donor", 1, "Mona", "mona@example.com", "", "en", Set.of("email"), "email");
        Recipient beneficiary = new Recipient("beneficiary", 2, "Hoda", "", "+20 100 000 0399", "ar", Set.of("sms"), "sms");
        Message email = app.communication.sendTemplate(donor, "thank_you", false,
                Map.of("name", "Mona", "amount", "500.00 EGP")).get(0);
        Message sms = app.communication.sendTemplate(beneficiary, "distribution", false,
                Map.of("name", "Hoda", "item", "Food box", "quantity", "1")).get(0);

        assertEquals("email", email.getChannel());
        assertFalse("donor email is tracked", email.getTrackingId().isEmpty());
        assertTrue("donor email is branded", email.getSubject().startsWith("[Nour Community Foundation]"));
        assertEquals("sms", sms.getChannel());
        assertTrue("no tracking for beneficiaries (privacy)", sms.getTrackingId().isEmpty());
        assertTrue("Arabic first", sms.getBody().startsWith("مرحباً Hoda"));
    }
}
