package nonprofit.patterns.strategy.communication;

import java.util.List;

import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.BrandingDecorator;
import nonprofit.patterns.decorator.Message;
import nonprofit.patterns.decorator.SignatureDecorator;
import nonprofit.patterns.decorator.TrackingDecorator;
import nonprofit.patterns.decorator.UnsubscribeFooterDecorator;

/** PATTERN: Strategy | ROLE: ConcreteStrategy for donors. */
public class DonorCommunicationStrategy implements CommunicationStrategy {

    @Override
    public List<String> selectChannels(Recipient recipient, boolean urgent) {
        if (recipient.accepts(recipient.preferredChannel())) {
            return List.of(recipient.preferredChannel());
        }
        return CommunicationStrategy.firstAccepted(recipient, "email", "whatsapp", "sms");
    }

    @Override
    public Message decorate(Message message, Recipient recipient, String channel) {
        Message decorated = new BrandingDecorator(CommunicationStrategy.localise(message, recipient));
        decorated = new SignatureDecorator(decorated, "Donor Relations Team");
        if ("email".equals(channel)) {
            decorated = new TrackingDecorator(decorated);
        }
        return new UnsubscribeFooterDecorator(decorated);
    }
}
