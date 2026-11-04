package nonprofit.model;

import java.time.LocalDateTime;

/** Log of one communication attempt: sent, failed, or skipped (no consent / inactive channel). */
public class Message extends Entity {

    private static final long serialVersionUID = 1L;

    private final String recipientKind;
    private final long recipientId;
    private final String recipientName;
    private final String channel;
    private final String address;
    private final String topic;
    private final String subject;
    private final String body;
    private final String status;
    private final String trackingId;
    private final LocalDateTime sentAt = LocalDateTime.now().withNano(0);

    public Message(Recipient recipient, String channel, String topic, String subject, String body,
                   String status, String trackingId) {
        this.recipientKind = recipient.kind();
        this.recipientId = recipient.id();
        this.recipientName = recipient.name();
        this.channel = channel;
        this.address = recipient.addressFor(channel);
        this.topic = topic;
        this.subject = subject;
        this.body = body;
        this.status = status;
        this.trackingId = trackingId;
    }

    public String getRecipientKind() { return recipientKind; }
    public long getRecipientId() { return recipientId; }
    public String getRecipientName() { return recipientName; }
    public String getChannel() { return channel; }
    public String getAddress() { return address; }
    public String getTopic() { return topic; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public String getStatus() { return status; }
    public boolean isSent() { return "sent".equals(status); }
    public String getTrackingId() { return trackingId; }
    public LocalDateTime getSentAt() { return sentAt; }
}
