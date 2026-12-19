package nonprofit.patterns.decorator.classes;

import java.util.Map;

import nonprofit.patterns.decorator.interfaces.Message;
import nonprofit.patterns.decorator.interfaces.MessageDecorator;
import nonprofit.patterns.singleton.classes.Configuration;

/** PATTERN: Decorator | ROLE: ConcreteDecorator - closes the message with the sender's signature. */
public class SignatureDecorator extends MessageDecorator {

    private final String signer;

    public SignatureDecorator(Message wrapped, String signer) {
        super(wrapped);
        this.signer = signer;
    }

    @Override
    protected RenderedMessage decorate(RenderedMessage inner, Map<String, String> metadata) {
        String org = Configuration.getInstance().get("organisation.name");
        return with(inner, inner.subject(), inner.body() + "\n\nWith gratitude,\n" + signer + "\n" + org);
    }
}
