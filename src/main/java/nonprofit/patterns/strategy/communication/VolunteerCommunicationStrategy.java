package nonprofit.patterns.strategy.communication;

import java.util.ArrayList;
import java.util.List;
import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.BrandingDecorator;
import nonprofit.patterns.decorator.Content;
import nonprofit.patterns.decorator.SignatureDecorator;
import nonprofit.patterns.decorator.UnsubscribeDecorator;

/** Volunteers: email then SMS, SMS first when urgent. */
// PATTERN: Strategy | ROLE: ConcreteStrategy
public class VolunteerCommunicationStrategy implements CommunicationStrategy {
    public List<String> channels(Recipient r, boolean urgent) {
        List<String> list = new ArrayList<String>();
        if (urgent) {
            list.add("sms");
            list.add("email");
        } else {
            list.add("email");
            list.add("sms");
        }
        return list;
    }

    public Content decorate(Content body, String channel) {
        Content c = new SignatureDecorator(new BrandingDecorator(body));
        return new UnsubscribeDecorator(c);
    }
}
