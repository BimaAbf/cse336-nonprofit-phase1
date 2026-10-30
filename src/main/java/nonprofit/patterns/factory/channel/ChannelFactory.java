package nonprofit.patterns.factory.channel;

import nonprofit.core.DomainException;

/** Creates channels by code; all of them write to one outbox. */
// PATTERN: Factory | ROLE: Creator
public class ChannelFactory {
    private Outbox outbox;

    public ChannelFactory(Outbox outbox) {
        this.outbox = outbox;
    }

    public Outbox outbox() {
        return outbox;
    }

    public Channel create(String code) {
        if ("email".equals(code)) {
            return new EmailChannel();
        }
        if ("sms".equals(code)) {
            return new SmsChannel();
        }
        if ("facebook".equals(code) || "x".equals(code)) {
            return new SocialMediaChannel(code);
        }
        throw new DomainException("Unknown channel");
    }
}
