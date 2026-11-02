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

    private static String logTable(List<MessageLog> log) {
        List<String[]> rows = new ArrayList<String[]>();
        for (int i = log.size() - 1; i >= 0; i--) {
            MessageLog m = log.get(i);
            rows.add(new String[] {m.recipientName, m.channel, m.subject, m.status});
        }
        return Html.table(new String[] {"Recipient", "Channel", "Subject", "Status"}, rows);
    }

    private static String outboxList(List<String> lines) {
        StringBuilder sb = new StringBuilder("<pre>");
        for (int i = 0; i < lines.size(); i++) {
            sb.append(Html.esc(lines.get(i))).append('\n');
        }
        return sb.append("</pre>").toString();
    }
}
