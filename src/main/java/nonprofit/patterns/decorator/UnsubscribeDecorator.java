package nonprofit.patterns.decorator;

/** Adds the opt-out sentence. */
// PATTERN: Decorator | ROLE: ConcreteDecorator
public class UnsubscribeDecorator extends ContentDecorator {
    public UnsubscribeDecorator(Content inner) {
        super(inner);
    }

    public String render() {
        return inner.render() + "\n\nTo stop these messages reply STOP.";
    }
}
