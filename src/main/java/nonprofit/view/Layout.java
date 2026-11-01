package nonprofit.view;

import nonprofit.patterns.singleton.Configuration;

/** Page frame: navigation, title and a tiny stylesheet. */
public class Layout {
    private static final String CSS = "body{font-family:sans-serif;margin:1em 2em}nav a{margin-right:1em}"
            + "table{border-collapse:collapse}td,th{border:1px solid #999;padding:3px 8px}"
            + "form.inline{display:inline}.err{color:#a00}";
    private static final String[] PATHS = {"/", "/donors", "/donations", "/volunteers", "/events",
        "/beneficiaries", "/communication", "/lookups"};
    private static final String[] NAMES = {"Dashboard", "Donors", "Donations", "Volunteers", "Events",
        "Beneficiaries", "Communication", "Lookups"};

    public static String page(String title, String body) {
        String org = Configuration.getInstance().get("organisation.name", "Nour Community Foundation");
        StringBuilder sb = new StringBuilder("<!DOCTYPE html><html><head><meta charset=\"UTF-8\">");
        sb.append("<title>").append(Html.esc(title)).append("</title><style>").append(CSS).append("</style></head><body>");
        sb.append("<h3>").append(Html.esc(org)).append("</h3><nav>");
        for (int i = 0; i < PATHS.length; i++) {
            sb.append(Html.link(PATHS[i], NAMES[i]));
            sb.append(' ');
        }
        sb.append("</nav><h1>").append(Html.esc(title)).append("</h1>").append(body);
        return sb.append("</body></html>").toString();
    }

    public static String error(String title, String message) {
        return page(title, "<p class=\"err\">" + Html.esc(message) + "</p>");
    }
}
