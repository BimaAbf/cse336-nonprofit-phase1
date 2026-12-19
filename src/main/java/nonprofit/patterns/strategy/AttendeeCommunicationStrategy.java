package nonprofit.patterns.strategy;

import java.util.List;

import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.BrandingDecorator;
import nonprofit.patterns.decorator.Message;

/** PATTERN: Strategy | ROLE: ConcreteStrategy for event attendees (email, else SMS). */
public class AttendeeCommunicationStrategy implements CommunicationStrategy {

    @Override
    public List<String> selectChannels(Recipient recipient, boolean urgent) {
        return CommunicationStrategy.firstAccepted(recipient, "email", "sms");
    }

    @Override
    public Message decorate(Message message, Recipient recipient, String channel) {
        return new BrandingDecorator(message);
    }
}
