package nonprofit.patterns.factory.channel;

import java.util.Map;
import java.util.function.BiFunction;

import nonprofit.core.DomainException;
import nonprofit.model.service.Outbox;
import nonprofit.patterns.singleton.Configuration;

/**
 * PATTERN: Factory | ROLE: Factory (creator) of Channel products
 * WHY: the communication service only knows channel codes ("email", "sms", "facebook") from the
 *      communication_channels look-up table. The factory turns a code into the right object using
 *      the mapping in config/settings.properties (factory.channel.*), so adding a channel is one
 *      class plus one configuration line.
 */
public class ChannelFactory {

    private static final Map<String, BiFunction<String, Outbox, Channel>> PRODUCTS = Map.of(
            "EmailChannel", EmailChannel::new,
            "SmsChannel", SmsChannel::new,
            "WhatsAppChannel", WhatsAppChannel::new,
            "SocialMediaChannel", SocialMediaChannel::new);

    private final Outbox outbox;
    private final Map<String, String> mapping;

    public ChannelFactory(Outbox outbox) {
        this.outbox = outbox;
        this.mapping = Configuration.getInstance().withPrefix("factory.channel.");
    }

    public boolean supports(String code) {
        String className = mapping.get(code);
        return className != null && PRODUCTS.containsKey(className);
    }

    public Channel create(String code) {
        if (!supports(code)) {
            throw new DomainException("No channel class is configured for '" + code + "'.");
        }
        return PRODUCTS.get(mapping.get(code)).apply(code, outbox);
    }
}
