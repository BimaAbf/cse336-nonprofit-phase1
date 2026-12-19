package nonprofit.patterns.adapter.social;

import java.util.Map;

import nonprofit.model.service.Outbox;
import nonprofit.patterns.factory.channel.Channel;
import nonprofit.vendor.social.FacebookGraphClient;
import nonprofit.vendor.social.GraphResponse;

/**
 * PATTERN: Adapter (object adapter) | ROLE: Adapter
 * Target: Channel (the interface CommunicationService already uses for e-mail, SMS, WhatsApp).
 * Adaptee: FacebookGraphClient (simulated vendor client).
 * Translation done here: send(address, subject, body) -> publishPagePost(pageId, body, token),
 * with the page id and token taken from the settings; GraphResponse -> DeliveryResult.
 * Also a ConcreteProduct of ChannelFactory (factory.channel.facebook=FacebookPageAdapter).
 */
public class FacebookPageAdapter extends Channel {

    private final FacebookGraphClient client;
    private final String pageId;
    private final String accessToken;

    public FacebookPageAdapter(String code, Outbox outbox, FacebookGraphClient client,
                               String pageId, String accessToken) {
        super(code, outbox);
        this.client = client;
        this.pageId = pageId;
        this.accessToken = accessToken;
    }

    @Override
    public DeliveryResult send(String pageHandle, String subject, String body) {
        GraphResponse response = client.publishPagePost(pageId, body, accessToken);
        if (!response.isSuccess()) {
            return new DeliveryResult(false, response.error());
        }
        outbox.write(code(), pageHandle, Map.of("post", body, "post_id", response.id()));
        return new DeliveryResult(true, "posted to the Facebook page as post " + response.id());
    }
}
