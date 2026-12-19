package nonprofit.patterns.factory.classes;

import java.util.Map;

import nonprofit.model.service.Outbox;
import nonprofit.patterns.factory.interfaces.Channel;

/** PATTERN: Factory | ROLE: ConcreteProduct - WhatsApp (simulated): phone number, bold subject. */
public class WhatsAppChannel extends Channel {

    public WhatsAppChannel(String code, Outbox outbox) {
        super(code, outbox);
    }

    @Override
    public DeliveryResult send(String address, String subject, String body) {
        if (!isPhoneNumber(address)) {
            return new DeliveryResult(false, "'" + address + "' is not a phone number");
        }
        outbox.write(code(), address, Map.of("body", "*" + subject + "*\n" + body));
        return new DeliveryResult(true, "queued in outbox");
    }
}
