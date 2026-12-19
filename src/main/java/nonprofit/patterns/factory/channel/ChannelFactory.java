package nonprofit.patterns.factory.channel;

import java.util.Map;
import java.util.function.BiFunction;

import nonprofit.core.DomainException;
import nonprofit.model.service.Outbox;
import nonprofit.patterns.adapter.social.FacebookPageAdapter;
import nonprofit.patterns.adapter.social.XPostAdapter;
import nonprofit.patterns.singleton.Configuration;
import nonprofit.vendor.social.FacebookGraphClient;
import nonprofit.vendor.social.XApiClient;

/**
 * PATTERN: Factory | ROLE: Factory (creator) of Channel products
 * WHY: the communication service only knows channel codes ("email", "sms", "facebook") from the
 *      communication_channels look-up table. The factory turns a code into the right object using
 *      the mapping in config/settings.properties (factory.channel.*), so adding a channel is one
 *      class plus one configuration line. The social channels are Adapters (FacebookPageAdapter,
 *      XPostAdapter) around simulated vendor clients, which this factory creates once and shares.
 */
public class ChannelFactory {

    private final Map<String, BiFunction<String, Outbox, Channel>> products;
    private final Outbox outbox;
    private final Map<String, String> mapping;

    public ChannelFactory(Outbox outbox) {
        Configuration config = Configuration.getInstance();
        this.outbox = outbox;
        this.mapping = config.withPrefix("factory.channel.");
        FacebookGraphClient facebook = new FacebookGraphClient();
        XApiClient x = new XApiClient(config.get("social.x.bearer_token"));
        String pageId = config.get("social.facebook.page_id");
        String pageToken = config.get("social.facebook.access_token");
        this.products = Map.of(
                "EmailChannel", EmailChannel::new,
                "SmsChannel", SmsChannel::new,
                "WhatsAppChannel", WhatsAppChannel::new,
                "FacebookPageAdapter", (code, out) -> new FacebookPageAdapter(code, out, facebook, pageId, pageToken),
                "XPostAdapter", (code, out) -> new XPostAdapter(code, out, x));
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
