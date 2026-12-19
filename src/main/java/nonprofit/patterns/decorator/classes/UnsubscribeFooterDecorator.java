package nonprofit.patterns.decorator.classes;

import java.util.Map;

import nonprofit.patterns.decorator.interfaces.Message;
import nonprofit.patterns.decorator.interfaces.MessageDecorator;
import nonprofit.patterns.singleton.classes.Configuration;

/**
 * PATTERN: Decorator | ROLE: ConcreteDecorator - consent requirement: tells people how to stop
 * receiving messages.
 */
public class UnsubscribeFooterDecorator extends MessageDecorator {

    public UnsubscribeFooterDecorator(Message wrapped) {
        super(wrapped);
    }

    @Override
    protected RenderedMessage decorate(RenderedMessage inner, Map<String, String> metadata) {
        String contact = Configuration.getInstance().get("organisation.email");
        return with(inner, inner.subject(),
                inner.body() + "\n\nTo stop these messages reply STOP or write to " + contact + ".");
    }
}
