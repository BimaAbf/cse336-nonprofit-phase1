package nonprofit.patterns.factory.classes;

import java.util.Map;

import nonprofit.model.service.Outbox;
import nonprofit.patterns.factory.interfaces.Channel;

/** PATTERN: Factory | ROLE: ConcreteProduct - SMS (simulated), counted in 160-character segments. */
public class SmsChannel extends Channel {

    static final int SEGMENT_LENGTH = 160;

    public SmsChannel(String code, Outbox outbox) {
        super(code, outbox);
    }

    @Override
    public DeliveryResult send(String address, String subject, String body) {
        if (!isPhoneNumber(address)) {
            return new DeliveryResult(false, "'" + address + "' is not a phone number");
        }
        int segments = (body.length() + SEGMENT_LENGTH - 1) / SEGMENT_LENGTH;
        outbox.write(code(), address, Map.of("body", body, "segments", String.valueOf(segments)));
        return new DeliveryResult(true, segments + " SMS segment(s)");
    }
}
