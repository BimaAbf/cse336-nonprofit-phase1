package nonprofit.patterns.decorator;

/** Base class of all wrappers: holds the content it wraps. */
// PATTERN: Decorator | ROLE: Decorator (abstract)
public abstract class ContentDecorator implements Content {
    protected Content inner;

    public ContentDecorator(Content inner) {
        this.inner = inner;
    }
}
