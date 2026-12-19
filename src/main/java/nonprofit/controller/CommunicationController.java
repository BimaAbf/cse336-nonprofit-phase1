package nonprofit.controller;

import java.util.List;

import nonprofit.patterns.facade.NonProfitFacade;
import nonprofit.view.CommunicationView;

/** Communication Module controller: send to a group, post on social media, see the log. */
public final class CommunicationController {

    private final FacadeSource facades;

    public CommunicationController(FacadeSource facades) {
        this.facades = facades;
    }

    private NonProfitFacade facade(Request request) {
        return facades.forRequest(request);
    }

    public void register(Router router) {
        router.get("/communication", this::index);
        router.post("/communication/send", this::send);
        router.post("/communication/social", this::postSocial);
    }

    private Response index(Request request) {
        NonProfitFacade.CommunicationOverview c = facade(request).communicationOverview();
        return Response.html(CommunicationView.render(request, c.audiences(), c.socialChannels(),
                c.recentMessages(), c.outboxTail()));
    }

    private Response send(Request request) {
        NonProfitFacade.Delivery delivery = facade(request).sendAnnouncement(request.param("audience"),
                request.param("subject").trim(), request.param("body").trim(), request.has("urgent"));
        return Response.redirect("/communication", delivery.sent() + " message(s) sent, "
                + (delivery.attempted() - delivery.sent())
                + " skipped (no consent, inactive channel or invalid address).", "success");
    }

    private Response postSocial(Request request) {
        List<String> platforms = request.params("platforms");
        int posted = facade(request).postOnSocialMedia(platforms, request.param("text").trim());
        return Response.redirect("/communication", "Posted on " + posted + " platform(s).", "success");
    }
}
