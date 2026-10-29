package nonprofit.patterns.decorator;

import nonprofit.patterns.singleton.Configuration;

/** Adds a closing signature. */
// PATTERN: Decorator | ROLE: ConcreteDecorator
public class SignatureDecorator extends ContentDecorator {
    public SignatureDecorator(Content inner) {
        super(inner);
    }

    public String render() {
        String org = Configuration.getInstance().get("organisation.name", "Nour Community Foundation");
        return inner.render() + "\n\nWith gratitude,\n" + org;
    }
}
