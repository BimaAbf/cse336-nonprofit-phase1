package nonprofit.controller;

import java.util.HashMap;
import java.util.Map;
import nonprofit.core.DomainException;
import nonprofit.view.Layout;

/** Picks a controller by the first path segment. */
public class Router {
    private Map<String, Controller> controllers = new HashMap<String, Controller>();

    public void add(String prefix, Controller c) {
        controllers.put(prefix, c);
    }

    public Response route(Request r) {
        String[] parts = r.path.split("/");
        String first = "";
        if (parts.length > 1) {
            first = parts[1];
        }
        Controller c = controllers.get(first);
        if (c == null) {
            return Response.notFound("No page at " + r.path);
        }
        try {
            return c.handle(r);
        } catch (DomainException ex) {
            Response bad = Response.page(Layout.error("Error", ex.getMessage()));
            bad.status = 400;
            return bad;
        }
    }
}
