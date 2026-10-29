package nonprofit.patterns.factory.channel;

import nonprofit.model.Recipient;

/** SMS. */
// PATTERN: Factory | ROLE: ConcreteProduct
public class SmsChannel extends Channel {
    public String code() {
        return "sms";
    }

    public boolean canReach(Recipient r) {
        return r.phone != null && r.phone.trim().length() > 0;
    }

    public String addressOf(Recipient r) {
        return r.phone;
    }
}
