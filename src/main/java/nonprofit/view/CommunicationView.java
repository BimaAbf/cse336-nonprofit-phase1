package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nonprofit.controller.Request;
import nonprofit.model.Message;

/** Communication centre: send to a group, message log and outbox. */
public final class CommunicationView {

    private CommunicationView() {
    }

    public static String render(Request request, Map<String, String> audiences,
                                List<Message> messages, List<String> outbox) {
        String log = Html.rows(messages, m -> "<tr><td style=\"white-space:nowrap\">" + esc(m.getSentAt().toString().replace('T', ' '))
                + "</td><td>" + esc(m.getRecipientName()) + "<br><span class=\"hint\">" + esc(m.getRecipientKind()) + " "
                + esc(m.getAddress()) + "</span></td><td>" + esc(m.getChannel()) + "</td><td>" + esc(m.getTopic())
                + "</td><td>" + Html.badge(m.getStatus()) + "</td><td><details><summary>"
                + esc(m.getSubject().isBlank() ? shorten(m.getBody()) : m.getSubject())
                + "</summary><pre class=\"message\">" + esc(m.getBody()) + "</pre></details></td></tr>", 6, "No messages yet.");
        String lines = outbox.isEmpty() ? "<p class=\"hint\">The outbox is empty.</p>"
                : outbox.stream().map(l -> "<pre class=\"message\">" + esc(l) + "</pre>").collect(Collectors.joining());
        return Layout.page(request, "Communication", """
                <h1>Communication centre</h1>
                <p class="subtitle">All channels are simulated: messages are written to <code>data/outbox.txt</code>, nothing is really sent.</p>
                <div>
                  <form method="post" action="/communication/send" class="stacked panel">
                    <strong>Send to a group</strong>
                    %s
                    <label for="audience">Audience *</label><select id="audience" name="audience">%s</select>
                    <label for="subject">Subject *</label><input id="subject" type="text" name="subject" required>
                    <label for="body">Message *</label><textarea id="body" name="body" required></textarea>
                    <div class="check-row"><label class="inline"><input type="checkbox" name="urgent" value="true"> Urgent (volunteers get SMS/WhatsApp)</label></div>
                    <p style="margin-top:12px"><button type="submit">Send</button></p>
                  </form>
                </div>
                <h2>Message log</h2>
                <div class="table-wrap"><table><tr><th>When</th><th>To</th><th>Channel</th><th>Topic</th><th>Status</th><th>Message</th></tr>%s</table></div>
                <h2>Outbox file (last %d lines)</h2>
                %s
                """.formatted(Html.patternNote("Strategy picks the channel per person (consent, preference, urgency); "
                        + "Decorators add branding, signature and unsubscribe text; "
                        + "<code>ChannelFactory</code> builds each channel."), Html.options(audiences, ""), log,
                outbox.size(), lines));
    }

    private static String shorten(String text) {
        return text.length() > 40 ? text.substring(0, 40) + "..." : text;
    }
}
