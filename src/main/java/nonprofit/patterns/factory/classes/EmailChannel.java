package nonprofit.patterns.factory.classes;

import java.util.Map;

import nonprofit.model.service.Outbox;
import nonprofit.patterns.factory.interfaces.Channel;

/** PATTERN: Factory | ROLE: ConcreteProduct - email (simulated). */
public class EmailChannel extends Channel {

    public EmailChannel(String code, Outbox outbox) {
        super(code, outbox);
    }

    @Override
    public DeliveryResult send(String address, String subject, String body) {
        if (!address.contains("@")) {
            return new DeliveryResult(false, "'" + address + "' is not an email address");
        }
        outbox.write(code(), address, Map.of("subject", subject, "body", body));
        return new DeliveryResult(true, "queued in outbox");
    }
}
