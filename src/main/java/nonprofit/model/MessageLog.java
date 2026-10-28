package nonprofit.model;

/** One message attempt (sent or skipped). */
public class MessageLog extends Entity {
    public String recipientName = "";
    public String channel = "";
    public String address = "";
    public String subject = "";
    public String body = "";
    public String status = "";
}
