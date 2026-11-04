package nonprofit.controller;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

/**
 * Entry point of every HTTP request (MVC front controller). It turns the JDK HttpExchange into a
 * Request, lets the Router pick the controller, and writes the Response back. The stylesheet is
 * served from web/admin.css.
 */
public final class FrontController implements HttpHandler {

    private static final Path STYLESHEET = Path.of("web", "admin.css");

    private final Router router;

    public FrontController(Router router) {
        this.router = router;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            Response response = respond(exchange);
            if (response.location() != null) {
                exchange.getResponseHeaders().set("Location", response.location());
            }
            exchange.getResponseHeaders().set("Content-Type", response.contentType());
            exchange.sendResponseHeaders(response.status(), response.body().length == 0 ? -1 : response.body().length);
            if (response.body().length > 0) {
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(response.body());
                }
            }
        }
    }

    private Response respond(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/static/admin.css")) {
            return Response.css(Files.readAllBytes(STYLESHEET));
        }
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Request request = new Request(exchange.getRequestMethod(), path,
                exchange.getRequestURI().getRawQuery(), body,
                exchange.getRequestHeaders().getFirst("Referer"));
        return router.dispatch(request);
    }
}
