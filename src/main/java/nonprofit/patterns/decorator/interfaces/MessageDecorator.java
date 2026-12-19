package nonprofit.patterns.decorator.interfaces;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import nonprofit.patterns.decorator.classes.RenderedMessage;

/**
 * PATTERN: Decorator | ROLE: abstract Decorator - has-a Message (the one it wraps) and is-a
 * Message, so decorators can wrap each other in any order. render() asks the wrapped message
 * first, then lets the subclass add its extra.
 */
public abstract class MessageDecorator implements Message {

    private final Message wrapped;

    protected MessageDecorator(Message wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public final RenderedMessage render() {
        RenderedMessage inner = wrapped.render();
        Map<String, String> metadata = new HashMap<>(inner.metadata());
        RenderedMessage decorated = decorate(inner, metadata);
        List<String> decorators = new ArrayList<>(inner.decorators());
        decorators.add(getClass().getSimpleName());
        return new RenderedMessage(decorated.subject(), decorated.body(), decorators, metadata);
    }

    /** Add this decorator's extra to the inner result; may put values into metadata. */
    protected abstract RenderedMessage decorate(RenderedMessage inner, Map<String, String> metadata);

    @Override
    public String topic() {
        return wrapped.topic();
    }

    @Override
    public Map<String, String> context() {
        return wrapped.context();
    }

    protected static RenderedMessage with(RenderedMessage inner, String subject, String body) {
        return new RenderedMessage(subject, body, inner.decorators(), inner.metadata());
    }
}
