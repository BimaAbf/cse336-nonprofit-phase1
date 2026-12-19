package nonprofit.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** What a controller returns: an HTML page (or CSS), or a redirect with an optional flash message. */
public record Response(int status, String contentType, byte[] body, String location, String cookie) {

    public Response(int status, String contentType, byte[] body, String location) {
        this(status, contentType, body, location, null);
    }

    /** The same response, also setting a cookie (the value of a Set-Cookie header). */
    public Response withCookie(String setCookie) {
        return new Response(status, contentType, body, location, setCookie);
    }

    public static Response html(String page) {
        return html(200, page);
    }

    public static Response html(int status, String page) {
        return new Response(status, "text/html; charset=utf-8", page.getBytes(StandardCharsets.UTF_8), null);
    }

    public static Response css(byte[] stylesheet) {
        return new Response(200, "text/css; charset=utf-8", stylesheet, null);
    }

    public static Response redirect(String location) {
        return new Response(303, "text/plain", new byte[0], location);
    }

    /** Redirect and show a message on the next page (kind = success or error). */
    public static Response redirect(String location, String flash, String kind) {
        String target = location.replaceAll("[?&]flash=[^&]*&kind=[a-z]+(&undo=1)?", "");
        String separator = target.contains("?") ? "&" : "?";
        return redirect(target + separator + "flash=" + URLEncoder.encode(flash, StandardCharsets.UTF_8)
                + "&kind=" + kind);
    }

    /**
     * Redirect after a Command ran: the success message gets an "Undo" button that asks the
     * CommandInvoker to undo the last action.
     */
    public static Response redirectWithUndo(String location, String flash) {
        Response response = redirect(location, flash, "success");
        return redirect(response.location() + "&undo=1");
    }
}
