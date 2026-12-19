package nonprofit.patterns.adapter;

import java.util.ArrayList;
import java.util.List;

/**
 * SIMULATED client of a micro-blogging API (named after X's API, but nothing is sent anywhere:
 * posts stay in memory).
 * PATTERN: Adapter | ROLE: Adaptee - one method, createPost(text), that returns a numeric post id
 * and throws XApiException when the text is empty or longer than 280 characters. XPostAdapter
 * turns our Channel.send(...) into this call.
 */
public class XApiClient {

    public static final int MAX_LENGTH = 280;

    private final String bearerToken;
    private final List<String> posts = new ArrayList<>();

    public XApiClient(String bearerToken) {
        this.bearerToken = bearerToken;
    }

    public synchronized long createPost(String text) {
        if (bearerToken == null || bearerToken.isBlank()) {
            throw new XApiException(401, "Unauthorized");
        }
        if (text == null || text.isBlank()) {
            throw new XApiException(400, "Text is required");
        }
        if (text.codePointCount(0, text.length()) > MAX_LENGTH) {
            throw new XApiException(403, "Text is longer than " + MAX_LENGTH + " characters");
        }
        posts.add(text);
        return 1_790_000_000_000L + posts.size();
    }

    public synchronized int postCount() {
        return posts.size();
    }
}
