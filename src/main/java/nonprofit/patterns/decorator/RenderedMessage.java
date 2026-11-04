package nonprofit.patterns.decorator;

import java.util.List;
import java.util.Map;

/**
 * The final subject and body of a message, plus metadata added by decorators
 * (which decorators ran, the tracking id, whether the Arabic translation is full or partial).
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
