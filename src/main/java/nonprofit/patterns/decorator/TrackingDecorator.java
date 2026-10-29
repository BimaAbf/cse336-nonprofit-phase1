package nonprofit.patterns.decorator;

/** Adds a numbered tracking link. */
// PATTERN: Decorator | ROLE: ConcreteDecorator
public class TrackingDecorator extends ContentDecorator {
    private static int counter = 0;

    public TrackingDecorator(Content inner) {
        super(inner);
    }

    public String render() {
        counter++;
        return inner.render() + "\n\nTrack: http://nour.example/t/" + counter;
    }
}
