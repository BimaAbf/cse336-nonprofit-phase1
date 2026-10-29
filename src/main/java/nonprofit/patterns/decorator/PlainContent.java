package nonprofit.patterns.decorator;

/** Just the text, no extras. */
// PATTERN: Decorator | ROLE: ConcreteComponent
public class PlainContent implements Content {
    private String text;

    public PlainContent(String text) {
        this.text = text;
    }

    public String render() {
        return text;
    }
}
