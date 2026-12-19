package nonprofit.patterns.strategy.interfaces;

import java.util.List;

import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.interfaces.Message;

/**
 * PATTERN: Strategy | ROLE: Strategy interface. ConcreteStrategies: Donor-, Volunteer-,
 *          Beneficiary- and AttendeeCommunicationStrategy. Context: CommunicationService.
 * WHY: each audience is contacted differently. Donors get branded email on the channel they
 *      prefer; volunteers get fast SMS/WhatsApp for urgent news; beneficiaries get a short SMS
 *      with no branding. The service picks the strategy by recipient kind, so a new audience is
 *      one new class, not another branch in an if/else chain.
 */
public interface CommunicationStrategy {

    /** Channel codes to use, respecting consent. An empty list means: do not contact. */
    List<String> selectChannels(Recipient recipient, boolean urgent);

    /** Wrap the plain message with the decorators this audience needs on this channel. */
    Message decorate(Message message, Recipient recipient, String channel);

    /** The first channel in preference order that the recipient accepts. */
    static List<String> firstAccepted(Recipient recipient, String... channels) {
        for (String channel : channels) {
            if (recipient.accepts(channel)) {
                return List.of(channel);
            }
        }
        return List.of();
    }
}
