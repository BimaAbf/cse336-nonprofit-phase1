package nonprofit.patterns.decorator;

import nonprofit.patterns.singleton.Configuration;

/** Puts the organisation name above the text. */
// PATTERN: Decorator | ROLE: ConcreteDecorator
public class BrandingDecorator extends ContentDecorator {
    public BrandingDecorator(Content inner) {
        super(inner);
    }

    public String render() {
        String org = Configuration.getInstance().get("organisation.name", "Nour Community Foundation");
        return org + "\n\n" + inner.render();
    }
}
