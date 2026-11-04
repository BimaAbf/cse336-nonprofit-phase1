package nonprofit.patterns.decorator;

import java.util.Map;
import java.util.UUID;

import nonprofit.patterns.singleton.Configuration;

/** PATTERN: Decorator | ROLE: ConcreteDecorator - adds a tracking link (used on email only). */
public class TrackingDecorator extends MessageDecorator {

    public TrackingDecorator(Message wrapped) {
        super(wrapped);
    }

    @Override
    protected RenderedMessage decorate(RenderedMessage inner, Map<String, String> metadata) {
        String trackingId = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        metadata.put("tracking_id", trackingId);
        String site = Configuration.getInstance().get("organisation.website");
        return with(inner, inner.subject(), inner.body() + "\n\nView online: " + site + "/m/" + trackingId);
    }
}
