package nonprofit.patterns.strategy.classes;

import java.util.List;

import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.classes.BrandingDecorator;
import nonprofit.patterns.decorator.interfaces.Message;
import nonprofit.patterns.strategy.interfaces.CommunicationStrategy;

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
