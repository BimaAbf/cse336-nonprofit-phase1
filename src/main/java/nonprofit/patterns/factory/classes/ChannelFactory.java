package nonprofit.patterns.factory.classes;

import java.util.Map;
import java.util.function.BiFunction;

import nonprofit.core.DomainException;
import nonprofit.model.service.Outbox;
import nonprofit.patterns.factory.interfaces.Channel;
import nonprofit.patterns.singleton.classes.Configuration;

/**
 * PATTERN: Factory | ROLE: Factory (creator) of Channel products
 * WHY: the communication service only knows channel codes ("email", "sms", "whatsapp") from the
 *      communication_channels look-up table. The factory turns a code into the right object using
 *      the mapping in config/settings.properties (factory.channel.*), so adding a channel is one
 *      class plus one configuration line.
 */
public class ChannelFactory {

    private final Map<String, BiFunction<String, Outbox, Channel>> products;
    private final Outbox outbox;
    private final Map<String, String> mapping;

    public ChannelFactory(Outbox outbox) {
        Configuration config = Configuration.getInstance();
        this.outbox = outbox;
        this.mapping = config.withPrefix("factory.channel.");
        this.products = Map.of(
                "EmailChannel", EmailChannel::new,
                "SmsChannel", SmsChannel::new,
                "WhatsAppChannel", WhatsAppChannel::new);
    }

    public boolean supports(String code) {
        String className = mapping.get(code);
        return className != null && products.containsKey(className);
    }

    public Channel create(String code) {
        if (!supports(code)) {
            throw new DomainException("No channel class is configured for '" + code + "'.");
        }
        return products.get(mapping.get(code)).apply(code, outbox);
    }
}
