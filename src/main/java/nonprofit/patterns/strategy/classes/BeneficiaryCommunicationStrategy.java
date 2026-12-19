package nonprofit.patterns.strategy.classes;

import java.util.List;

import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.classes.UnsubscribeFooterDecorator;
import nonprofit.patterns.decorator.interfaces.Message;
import nonprofit.patterns.strategy.interfaces.CommunicationStrategy;

/**
 * PATTERN: Strategy | ROLE: ConcreteStrategy for beneficiaries - SMS only, with consent,
 * no branding header: their privacy comes first.
 */
public class BeneficiaryCommunicationStrategy implements CommunicationStrategy {

    @Override
    public List<String> selectChannels(Recipient recipient, boolean urgent) {
        return recipient.accepts("sms") ? List.of("sms") : List.of();
    }

    @Override
    public Message decorate(Message message, Recipient recipient, String channel) {
        return new UnsubscribeFooterDecorator(message);
    }
}
