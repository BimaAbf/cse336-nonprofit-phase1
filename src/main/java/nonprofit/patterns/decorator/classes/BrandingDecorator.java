package nonprofit.patterns.decorator.classes;

import java.util.Map;

import nonprofit.patterns.decorator.interfaces.Message;
import nonprofit.patterns.decorator.interfaces.MessageDecorator;
import nonprofit.patterns.singleton.classes.Configuration;

/** PATTERN: Decorator | ROLE: ConcreteDecorator - organisation name in the subject and a header. */
public class BrandingDecorator extends MessageDecorator {

    public BrandingDecorator(Message wrapped) {
        super(wrapped);
    }

    @Override
    protected RenderedMessage decorate(RenderedMessage inner, Map<String, String> metadata) {
        String org = Configuration.getInstance().get("organisation.name");
        return with(inner, "[" + org + "] " + inner.subject(),
                org + "\n" + "=".repeat(org.length()) + "\n\n" + inner.body());
    }
}
