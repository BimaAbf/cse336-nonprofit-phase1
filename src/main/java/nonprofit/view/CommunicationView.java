package nonprofit.view;

import java.util.ArrayList;
import java.util.List;
import nonprofit.model.LookupItem;
import nonprofit.model.MessageLog;

/** HTML for the communication page. */
public class CommunicationView {
    public static String page(List<LookupItem> channels, List<MessageLog> log, List<String> outbox) {
        String[] kinds = {"donor", "volunteer", "beneficiary"};
        String send = Html.options("Send to", "kind", kinds, "donor") + Html.input("Subject", "subject", "")
                + Html.input("Message", "body", "") + Html.check("Urgent", "urgent", false);
        String post = Html.lookup("Channel", "channel", social(channels), "") + Html.input("Text", "text", "");
        return "<h2>Send to a group</h2>" + Html.form("/communication/send", send)
                + "<h2>Social post</h2>" + Html.form("/communication/social", post)
                + "<h2>Message log</h2>" + logTable(log) + "<h2>Outbox</h2>" + outboxList(outbox);
    }

    private static List<LookupItem> social(List<LookupItem> channels) {
        List<LookupItem> result = new ArrayList<LookupItem>();
        for (int i = 0; i < channels.size(); i++) {
            if (channels.get(i).extra.equals("social")) {
                result.add(channels.get(i));
            }
        }
        return result;
    }
}
