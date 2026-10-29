package nonprofit.patterns.factory.channel;

import nonprofit.model.Recipient;

/** A way of delivering a message (simulated by writing to the outbox). */
// PATTERN: Factory | ROLE: Product
public abstract class Channel {
    public abstract String code();

    public abstract boolean canReach(Recipient r);

    public abstract String addressOf(Recipient r);

    public void send(Outbox out, String address, String subject, String body) {
        String flat = body.replace("\n", " / ");
        out.write("[" + code() + "] to " + address + " | " + subject + " | " + flat);
    }
}
