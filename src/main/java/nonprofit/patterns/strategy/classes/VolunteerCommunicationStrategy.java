package nonprofit.patterns.strategy.classes;

import java.util.List;

import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.classes.SignatureDecorator;
import nonprofit.patterns.decorator.classes.UnsubscribeFooterDecorator;
import nonprofit.patterns.decorator.interfaces.Message;
import nonprofit.patterns.strategy.interfaces.CommunicationStrategy;

/** PATTERN: Strategy | ROLE: ConcreteStrategy for volunteers (urgent = fast channel first). */
public class VolunteerCommunicationStrategy implements CommunicationStrategy {

    @Override
    public List<String> selectChannels(Recipient recipient, boolean urgent) {
        return urgent
                ? CommunicationStrategy.firstAccepted(recipient, "whatsapp", "sms", "email")
                : CommunicationStrategy.firstAccepted(recipient, "email", "sms");
    }

    @Override
    public Message decorate(Message message, Recipient recipient, String channel) {
        Message decorated = new SignatureDecorator(message, "Volunteer Coordinator");
        return "email".equals(channel) ? new UnsubscribeFooterDecorator(decorated) : decorated;
    }
}
