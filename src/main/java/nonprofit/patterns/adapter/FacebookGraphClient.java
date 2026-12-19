package nonprofit.patterns.adapter;

import java.util.ArrayList;
import java.util.List;

/**
 * SIMULATED client of a social network's page API (named after Facebook's Graph API, but
 * nothing is sent anywhere: posts stay in memory).
 * PATTERN: Adapter | ROLE: Adaptee - it wants a page id and an access token on every call and
 * returns a GraphResponse holding either a post id or an error, which is not our Channel
 * interface. FacebookPageAdapter makes it look like a Channel.
 */
public class FacebookGraphClient {

    private final List<String> timeline = new ArrayList<>();

    public synchronized GraphResponse publishPagePost(String pageId, String message, String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            return new GraphResponse(null, "OAuthException: an access token is required");
        }
        if (pageId == null || pageId.isBlank()) {
            return new GraphResponse(null, "GraphMethodException: unknown page");
        }
        if (message == null || message.isBlank()) {
            return new GraphResponse(null, "GraphMethodException: the post is empty");
        }
        timeline.add(message);
        return new GraphResponse(pageId + "_" + (1000 + timeline.size()), null);
    }

    /** How many posts the simulated page holds. */
    public synchronized int postCount() {
        return timeline.size();
    }
}
