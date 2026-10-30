package nonprofit.patterns.strategy.communication;

import java.util.ArrayList;
import java.util.List;
import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.ArabicDecorator;
import nonprofit.patterns.decorator.Content;
import nonprofit.patterns.decorator.UnsubscribeDecorator;

/** Beneficiaries: SMS only, with an Arabic greeting, no branding or tracking. */
// PATTERN: Strategy | ROLE: ConcreteStrategy
public class BeneficiaryCommunicationStrategy implements CommunicationStrategy {
    public List<String> channels(Recipient r, boolean urgent) {
        List<String> list = new ArrayList<String>();
        list.add("sms");
        return list;
    }

    public Content decorate(Content body, String channel) {
        Content c = new ArabicDecorator(body, "السلام عليكم");
        return new UnsubscribeDecorator(c);
    }
}
