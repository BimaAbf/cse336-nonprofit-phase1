package nonprofit.patterns.decorator.classes;

import java.util.List;
import java.util.Map;

/**
 * The final subject and body of a message, plus metadata added by decorators
 * (for example, which decorators ran).
 */
public record RenderedMessage(String subject, String body, List<String> decorators,
                              Map<String, String> metadata) {

    public RenderedMessage {
        decorators = List.copyOf(decorators);
        metadata = Map.copyOf(metadata);
    }

    public String meta(String key) {
        return metadata.getOrDefault(key, "");
    }
}
