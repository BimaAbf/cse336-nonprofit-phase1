package nonprofit.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import nonprofit.core.AccessDeniedException;
import nonprofit.core.DomainException;
import nonprofit.core.NotFoundException;
import nonprofit.view.ErrorView;

/**
 * Maps "GET /donors/{id}" style routes to controller methods.
 * Business-rule errors thrown by a service become a flash message: after a POST the user is sent
 * back to the page they came from, so controllers do not need try/catch blocks.
 */
public final class Router {

    @FunctionalInterface
    public interface Handler {
        Response handle(Request request);
    }

    private record Route(String method, String[] segments, Handler handler) {
    }

    private final List<Route> routes = new ArrayList<>();

    public void get(String pattern, Handler handler) {
        add("GET", pattern, handler);
    }

    public void post(String pattern, Handler handler) {
        add("POST", pattern, handler);
    }

    private void add(String method, String pattern, Handler handler) {
        routes.add(new Route(method, split(pattern), handler));
    }

    public Response dispatch(Request request) {
        String[] path = split(request.path());
        for (Route route : routes) {
            Map<String, String> params = match(route, request.method(), path);
            if (params != null) {
                request.setPathParams(params);
                return run(route.handler(), request);
            }
        }
        return Response.html(404, ErrorView.render(request, "Page not found: " + request.path()));
    }

    private static Response run(Handler handler, Request request) {
        try {
            return handler.handle(request);
        } catch (NotFoundException e) {
            return Response.html(404, ErrorView.render(request, e.getMessage()));
        } catch (AccessDeniedException e) {
            if ("POST".equals(request.method())) {
                String back = request.referer().isBlank() ? "/" : request.referer();
                return Response.redirect(back, e.getMessage(), "error");
            }
            return Response.html(403, ErrorView.render(request, e.getMessage()));
        } catch (DomainException | IllegalArgumentException e) {
            if ("POST".equals(request.method())) {
                String back = request.referer().isBlank() ? "/" : request.referer();
                return Response.redirect(back, e.getMessage(), "error");
            }
            return Response.html(400, ErrorView.render(request, e.getMessage()));
        }
    }

    private static Map<String, String> match(Route route, String method, String[] path) {
        if (!route.method().equals(method) || route.segments().length != path.length) {
            return null;
        }
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < path.length; i++) {
            String expected = route.segments()[i];
            if (expected.startsWith("{") && expected.endsWith("}")) {
                params.put(expected.substring(1, expected.length() - 1), path[i]);
            } else if (!expected.equals(path[i])) {
                return null;
            }
        }
        return params;
    }

    private static String[] split(String path) {
        String trimmed = path.replaceAll("^/+|/+$", "");
        return trimmed.isEmpty() ? new String[0] : trimmed.split("/");
    }
}
