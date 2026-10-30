package nonprofit.patterns.strategy.communication;

import java.util.ArrayList;
import java.util.List;
import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.BrandingDecorator;
import nonprofit.patterns.decorator.Content;
import nonprofit.patterns.decorator.SignatureDecorator;
import nonprofit.patterns.decorator.TrackingDecorator;
import nonprofit.patterns.decorator.UnsubscribeDecorator;

/** Donors: email first, then SMS; branded, signed, tracked by email. */
// PATTERN: Strategy | ROLE: ConcreteStrategy
public class DonorCommunicationStrategy implements CommunicationStrategy {
    public List<String> channels(Recipient r, boolean urgent) {
        List<String> list = new ArrayList<String>();
        list.add("email");
        list.add("sms");
        return list;
    }

    public Content decorate(Content body, String channel) {
        Content c = new SignatureDecorator(new BrandingDecorator(body));
        if ("email".equals(channel)) {
            c = new TrackingDecorator(c);
        }
        return new UnsubscribeDecorator(c);
    }
}
