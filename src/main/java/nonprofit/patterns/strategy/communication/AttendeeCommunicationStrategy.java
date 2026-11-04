package nonprofit.patterns.strategy.communication;

import java.util.List;

import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.BrandingDecorator;
import nonprofit.patterns.decorator.Message;
import nonprofit.patterns.decorator.TrackingDecorator;

/** PATTERN: Strategy | ROLE: ConcreteStrategy for event attendees (email, else SMS). */
public class AttendeeCommunicationStrategy implements CommunicationStrategy {

    @Override
    public List<String> selectChannels(Recipient recipient, boolean urgent) {
        return CommunicationStrategy.firstAccepted(recipient, "email", "sms");
    }

    @Override
    public Message decorate(Message message, Recipient recipient, String channel) {
        Message branded = new BrandingDecorator(message);
        return "email".equals(channel) ? new TrackingDecorator(branded) : branded;
    }
}
