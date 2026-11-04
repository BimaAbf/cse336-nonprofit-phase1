package nonprofit.patterns.strategy.communication;

import java.util.List;

import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.Message;
import nonprofit.patterns.decorator.UnsubscribeFooterDecorator;

/**
 * PATTERN: Strategy | ROLE: ConcreteStrategy for beneficiaries - SMS only, with consent,
 * no branding header and no tracking link: their privacy comes first.
 */
public class BeneficiaryCommunicationStrategy implements CommunicationStrategy {

    @Override
    public List<String> selectChannels(Recipient recipient, boolean urgent) {
        return recipient.accepts("sms") ? List.of("sms") : List.of();
    }

    @Override
    public Message decorate(Message message, Recipient recipient, String channel) {
        return new UnsubscribeFooterDecorator(CommunicationStrategy.localise(message, recipient));
    }
}
