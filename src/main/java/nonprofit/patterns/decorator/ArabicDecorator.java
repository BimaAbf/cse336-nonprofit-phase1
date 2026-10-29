package nonprofit.patterns.decorator;

/** Puts an Arabic line above the text. */
// PATTERN: Decorator | ROLE: ConcreteDecorator
public class ArabicDecorator extends ContentDecorator {
    private String arabicLine;

    public ArabicDecorator(Content inner, String arabicLine) {
        super(inner);
        this.arabicLine = arabicLine;
    }

    public String render() {
        return arabicLine + "\n" + inner.render();
    }
}
