package nonprofit.controller;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nonprofit.App;
import nonprofit.model.Message;
import nonprofit.model.Recipient;
import nonprofit.model.repository.LookupTable;
import nonprofit.view.CommunicationView;

/** Communication Module controller: send to a group, post on social media, see the log. */
public final class CommunicationController {

    private static final Map<String, String> AUDIENCES = audiences();

    private final App app;

    public CommunicationController(App app) {
        this.app = app;
    }

    public void register(Router router) {
        router.get("/communication", this::index);
        router.post("/communication/send", this::send);
        router.post("/communication/social", this::postSocial);
    }

    private Response index(Request request) {
        List<Message> messages = app.store.messages().all(Comparator.comparing(Message::getId).reversed())
                .stream().limit(40).toList();
        return Response.html(CommunicationView.render(request, AUDIENCES,
                app.lookups.options(LookupTable.COMMUNICATION_CHANNELS).stream()
                        .filter(c -> "social".equals(c.getExtra())).toList(),
                messages, app.outbox.tail(8)));
    }

    private Response send(Request request) {
        String subject = request.param("subject").trim();
        String body = request.param("body").trim();
        if (!AUDIENCES.containsKey(request.param("audience")) || subject.isEmpty() || body.isEmpty()) {
            return Response.redirect("/communication", "Choose an audience and write a subject and a message.", "error");
        }
        boolean urgent = request.has("urgent");
        int sent = 0;
        int total = 0;
        for (Recipient recipient : audience(request.param("audience"))) {
            for (Message message : app.communication.send(recipient, "announcement", subject, body, urgent, Map.of())) {
                total++;
                sent += message.isSent() ? 1 : 0;
            }
        }
        return Response.redirect("/communication", sent + " message(s) sent, " + (total - sent)
                + " skipped (no consent, inactive channel or invalid address).", "success");
    }

    private List<Recipient> audience(String key) {
        return switch (key) {
            case "donors" -> app.store.donors().all().stream().map(Recipient::of).toList();
            case "volunteers" -> app.store.volunteers().where(v -> v.isActive()).stream().map(Recipient::of).toList();
            default -> app.store.beneficiaries().all().stream().map(Recipient::of).toList();
        };
    }

    private static Map<String, String> audiences() {
        Map<String, String> audiences = new LinkedHashMap<>();
        audiences.put("donors", "All donors");
        audiences.put("volunteers", "Active volunteers");
        audiences.put("beneficiaries", "All beneficiaries");
        return audiences;
    }

    private Response postSocial(Request request) {
        String text = request.param("text").trim();
        List<String> platforms = request.params("platforms");
        if (text.isEmpty() || platforms.isEmpty()) {
            return Response.redirect("/communication", "Write the post and choose at least one platform.", "error");
        }
        int posted = app.communication.postSocial(platforms, text).size();
        return Response.redirect("/communication", "Posted on " + posted + " platform(s).", "success");
    }
}
