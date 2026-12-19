package nonprofit;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.sun.net.httpserver.HttpServer;

/** Starts the real web server on a free port and offers small GET / POST helpers. */
public abstract class WebTestCase extends AppTestCase {

    private HttpServer server;
    private String base;
    private final CookieManager cookies = new CookieManager();
    private final HttpClient following = HttpClient.newBuilder().cookieHandler(cookies)
            .followRedirects(HttpClient.Redirect.NORMAL).build();
    private final HttpClient direct = HttpClient.newBuilder().cookieHandler(cookies)
            .followRedirects(HttpClient.Redirect.NEVER).build();

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        server = app.start(0);
        base = "http://127.0.0.1:" + server.getAddress().getPort();
        signInAs("admin", "Admin#2026");
    }

    /** Sign in through the real sign-in page; the session cookie is kept for later requests. */
    protected HttpResponse<String> signInAs(String username, String password) throws Exception {
        cookies.getCookieStore().removeAll();
        return post("/login", "username", username, "password", password, "next", "/");
    }

    protected void signOut() {
        cookies.getCookieStore().removeAll();
    }

    @Override
    protected void tearDown() throws Exception {
        server.stop(0);
        super.tearDown();
    }

    protected HttpResponse<String> get(String path) throws Exception {
        return following.send(HttpRequest.newBuilder(URI.create(base + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    /** GET without following a redirect. */
    protected HttpResponse<String> getDirect(String path) throws Exception {
        return direct.send(HttpRequest.newBuilder(URI.create(base + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    /** POST a form (name, value, name, value...) and follow the redirect to the result page. */
    protected HttpResponse<String> post(String path, String... pairs) throws Exception {
        return following.send(form(path, pairs), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    /** POST without following the redirect, to check the status code itself. */
    protected HttpResponse<String> postDirect(String path, String... pairs) throws Exception {
        return direct.send(form(path, pairs), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpRequest form(String path, String... pairs) {
        String body = IntStream.range(0, pairs.length / 2)
                .mapToObj(i -> encode(pairs[2 * i]) + "=" + encode(pairs[2 * i + 1]))
                .collect(Collectors.joining("&"));
        return HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Referer", base + path)
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
    }

    private static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }
}
