package nonprofit.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** Single entry point: turns an HttpExchange into a Request and back. */
public class FrontController implements HttpHandler {
    private Router router;

    public FrontController(Router router) {
        this.router = router;
    }

    public void handle(HttpExchange ex) throws IOException {
        Request r = new Request();
        r.method = ex.getRequestMethod();
        r.path = ex.getRequestURI().getPath();
        parse(ex.getRequestURI().getRawQuery(), r);
        if (r.method.equals("POST")) {
            parse(readBody(ex.getRequestBody()), r);
        }
        Response resp = router.route(r);
        if (resp.redirect != null) {
            ex.getResponseHeaders().add("Location", resp.redirect);
        }
        ex.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
        byte[] bytes = resp.body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(resp.status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) {
            OutputStream out = ex.getResponseBody();
            out.write(bytes);
        }
        ex.close();
    }

    private String readBody(InputStream in) throws IOException {
        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }

    private void parse(String text, Request r) throws UnsupportedEncodingException {
        if (text == null || text.equals("")) {
            return;
        }
        String[] pairs = text.split("&");
        for (int i = 0; i < pairs.length; i++) {
            int eq = pairs[i].indexOf('=');
            if (eq < 0) {
                r.params.put(URLDecoder.decode(pairs[i], "UTF-8"), "");
            } else {
                String key = URLDecoder.decode(pairs[i].substring(0, eq), "UTF-8");
                r.params.put(key, URLDecoder.decode(pairs[i].substring(eq + 1), "UTF-8"));
            }
        }
    }
}
