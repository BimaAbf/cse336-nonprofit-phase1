package nonprofit.patterns.strategy.communication;

import java.util.List;
import nonprofit.model.Recipient;
import nonprofit.patterns.decorator.Content;

/** How one kind of person is contacted. Consent is checked by the service. */
// PATTERN: Strategy | ROLE: Strategy
public interface CommunicationStrategy {
    List<String> channels(Recipient r, boolean urgent);

    Content decorate(Content body, String channel);
}
