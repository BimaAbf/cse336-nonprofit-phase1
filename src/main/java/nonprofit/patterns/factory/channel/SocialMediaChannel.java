package nonprofit.patterns.factory.channel;

import nonprofit.model.Recipient;

/** Public posts on facebook or x. */
// PATTERN: Factory | ROLE: ConcreteProduct
public class SocialMediaChannel extends Channel {
    private String code;

    public SocialMediaChannel(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public boolean canReach(Recipient r) {
        return true;
    }

    public String addressOf(Recipient r) {
        return "public page";
    }
}
