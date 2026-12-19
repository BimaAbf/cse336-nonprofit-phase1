package nonprofit.patterns.decorator.classes;

import java.util.List;
import java.util.Map;

import nonprofit.patterns.decorator.interfaces.Message;

/** PATTERN: Decorator | ROLE: ConcreteComponent - the plain text written by staff or a template. */
public class TextMessage implements Message {

    private final String topic;
    private final String subject;
    private final String body;
    private final Map<String, String> context;

    public TextMessage(String topic, String subject, String body, Map<String, String> context) {
        this.topic = topic;
        this.subject = subject;
        this.body = body;
        this.context = Map.copyOf(context);
    }

    @Override
    public RenderedMessage render() {
        return new RenderedMessage(subject, body, List.of(), Map.of());
    }

    @Override
    public String topic() {
        return topic;
    }

    @Override
    public Map<String, String> context() {
        return context;
    }
}
