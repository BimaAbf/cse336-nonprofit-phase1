package nonprofit.patterns.adapter.social;

import java.util.Map;

import nonprofit.model.service.Outbox;
import nonprofit.patterns.factory.channel.Channel;
import nonprofit.vendor.social.XApiClient;
import nonprofit.vendor.social.XApiException;

/**
 * PATTERN: Adapter (object adapter) | ROLE: Adapter
 * Target: Channel. Adaptee: XApiClient (simulated vendor client).
 * Translation done here: send(address, subject, body) -> createPost(text). X refuses posts over
 * 280 characters, so the adapter shortens the text first (keeping the signature line), and turns
 * the vendor's XApiException into a failed DeliveryResult instead of letting it escape.
 * Also a ConcreteProduct of ChannelFactory (factory.channel.x=XPostAdapter).
 */
public class XPostAdapter extends Channel {

    private static final String ELLIPSIS = "...";

    private final XApiClient client;

    public XPostAdapter(String code, Outbox outbox, XApiClient client) {
        super(code, outbox);
        this.client = client;
    }

    @Override
    public DeliveryResult send(String pageHandle, String subject, String body) {
        String text = fit(body);
        try {
            long postId = client.createPost(text);
            outbox.write(code(), pageHandle, Map.of("post", text, "post_id", String.valueOf(postId)));
            String shortened = text.equals(body) ? "" : " (shortened to " + XApiClient.MAX_LENGTH + " characters)";
            return new DeliveryResult(true, "posted to X as post " + postId + shortened);
        } catch (XApiException e) {
            return new DeliveryResult(false, "X API " + e.status() + ": " + e.getMessage());
        }
    }

    /** Shorten the main text so the whole post, signature included, fits in 280 characters. */
    static String fit(String body) {
        if (body == null || body.length() <= XApiClient.MAX_LENGTH) {
            return body;
        }
        int split = body.lastIndexOf("\n\n");
        String signature = split > 0 && body.length() - split < XApiClient.MAX_LENGTH / 2 ? body.substring(split) : "";
        String main = signature.isEmpty() ? body : body.substring(0, split);
        int room = XApiClient.MAX_LENGTH - signature.length() - ELLIPSIS.length();
        if (Character.isHighSurrogate(main.charAt(room - 1))) {
            room--;
        }
        return main.substring(0, room).stripTrailing() + ELLIPSIS + signature;
    }
}
