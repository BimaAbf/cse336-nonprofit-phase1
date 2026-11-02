package nonprofit.controller;

import nonprofit.App;
import nonprofit.view.CommunicationView;
import nonprofit.view.Layout;

/** Communication module: group messages, social posts, message log. */
public class CommunicationController implements Controller {
    private App app;

    public CommunicationController(App app) {
        this.app = app;
    }

    public Response handle(Request r) {
        String a = r.action();
        if (a.equals("")) {
            String body = CommunicationView.page(app.lookups.active("communication_channels"),
                    app.communication.log(), app.outbox.lines());
            return Response.page(Layout.page("Communication", body));
        }
        if (a.equals("send")) {
            app.communication.sendToGroup(r.get("kind"), r.get("subject"), r.get("body"), r.flag("urgent"));
            return Response.redirect("/communication");
        }
        if (a.equals("social")) {
            app.communication.postToSocial(r.get("channel"), r.get("text"));
            return Response.redirect("/communication");
        }
        return Response.notFound("Unknown page " + r.path);
    }
}
