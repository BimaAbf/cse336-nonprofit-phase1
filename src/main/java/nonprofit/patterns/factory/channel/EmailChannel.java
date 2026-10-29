package nonprofit.patterns.factory.channel;

import nonprofit.model.Recipient;

/** Email. */
// PATTERN: Factory | ROLE: ConcreteProduct
public class EmailChannel extends Channel {
    public String code() {
        return "email";
    }

    public boolean canReach(Recipient r) {
        return r.email != null && r.email.contains("@");
    }

    public String addressOf(Recipient r) {
        return r.email;
    }
}
