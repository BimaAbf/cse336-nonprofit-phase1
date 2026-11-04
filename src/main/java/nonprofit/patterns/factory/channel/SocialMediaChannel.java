package nonprofit.patterns.factory.channel;

import java.util.Map;

import nonprofit.model.service.Outbox;

/**
 * PATTERN: Factory | ROLE: ConcreteProduct - a public post on the organisation's page
 * (Facebook, X...). The same class serves every platform; the code says which one.
 */
public class SocialMediaChannel extends Channel {

    public SocialMediaChannel(String code, Outbox outbox) {
        super(code, outbox);
    }

    @Override
    public DeliveryResult send(String pageHandle, String subject, String body) {
        outbox.write(code(), pageHandle, Map.of("post", body));
        return new DeliveryResult(true, "posted to " + code() + " page " + pageHandle);
    }
}
