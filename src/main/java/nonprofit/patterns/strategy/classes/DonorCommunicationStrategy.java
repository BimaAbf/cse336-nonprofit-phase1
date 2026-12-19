package nonprofit.patterns.strategy.classes;

import java.util.List;

import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.classes.BrandingDecorator;
import nonprofit.patterns.decorator.classes.SignatureDecorator;
import nonprofit.patterns.decorator.classes.UnsubscribeFooterDecorator;
import nonprofit.patterns.decorator.interfaces.Message;
import nonprofit.patterns.strategy.interfaces.CommunicationStrategy;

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
        Message decorated = new SignatureDecorator(new BrandingDecorator(message), "Donor Relations Team");
        return new UnsubscribeFooterDecorator(decorated);
    }
}
