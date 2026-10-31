package nonprofit.controller;

import nonprofit.view.Layout;

/** What a controller returns: a page, a redirect or an error. */
public class Response {
    public int status = 200;
    public String body = "";
    public String redirect;

    public static Response page(String html) {
        Response r = new Response();
        r.body = html;
        return r;
    }

    public static Response redirect(String url) {
        Response r = new Response();
        r.status = 303;
        r.redirect = url;
        return r;
    }

    public static Response notFound(String msg) {
        Response r = new Response();
        r.status = 404;
        r.body = Layout.error("Not found", msg);
        return r;
    }
}
