package nonprofit.patterns.factory.channel;

import nonprofit.model.service.Outbox;

/**
 * PATTERN: Factory | ROLE: Product (abstract). ConcreteProducts: EmailChannel, SmsChannel,
 * WhatsAppChannel, and the Adapters FacebookPageAdapter and XPostAdapter (Adapter pattern:
 * this class is their Target). All are SIMULATED: they write to the outbox file.
 */
public abstract class Channel {

    /** Outcome of one send attempt. */
    public record DeliveryResult(boolean ok, String detail) {
    }

    private final String code;
    protected final Outbox outbox;

    protected Channel(String code, Outbox outbox) {
        this.code = code;
        this.outbox = outbox;
    }

    public String code() {
        return code;
    }

    public abstract DeliveryResult send(String address, String subject, String body);

    protected static boolean isPhoneNumber(String address) {
        String digits = address.replace(" ", "").replaceFirst("^\\+", "");
        return !digits.isEmpty() && digits.chars().allMatch(Character::isDigit);
    }
}
