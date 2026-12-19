package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.List;

import nonprofit.controller.Request;
import nonprofit.model.Permission;
import nonprofit.model.User;
import nonprofit.patterns.singleton.Configuration;

/** The page frame shared by all admin pages: sidebar menu, flash message, content. */
public final class Layout {

    /** A menu entry, shown only to users whose role has the permission. */
    private record Link(String section, String label, String href, String activePrefix, Permission needs) {
        Link(String section, String label, String href, String activePrefix) {
            this(section, label, href, activePrefix, Permission.VIEW);
        }
    }

    private static final List<Link> MENU = List.of(
            new Link("", "Dashboard", "/", "/#"),
            new Link("Donations", "Donors", "/records/donors", "/donors"),
            new Link("Donations", "Donations", "/donations", "/donations"),
            new Link("Volunteers & events", "Volunteers", "/records/volunteers", "/volunteers"),
            new Link("Volunteers & events", "Events", "/records/events", "/events"),
            new Link("Beneficiaries", "Beneficiaries", "/records/beneficiaries", "/beneficiaries/", Permission.VIEW_PRIVATE),
            new Link("Beneficiaries", "Impact", "/impact", "/impact"),
            new Link("Communication", "Messages to people", "/communication", "/communication", Permission.VIEW_PRIVATE),
            new Link("Admin", "Look-up tables", "/admin/lookups", "/admin/lookups"),
            new Link("Admin", "Action history", "/admin/history", "/admin/history"),
            new Link("Admin", "Users and roles", "/admin/users", "/admin/users", Permission.ADMINISTER),
            new Link("Admin", "Audit log", "/admin/audit", "/admin/audit", Permission.ADMINISTER),
            new Link("Admin", "System", "/admin/system", "/admin/system", Permission.ADMINISTER));

    private Layout() {
    }

    public static String page(Request request, String title, String content) {
        String org = Configuration.getInstance().get("organisation.name");
        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>%s - %s</title>
                  <link rel="stylesheet" href="/static/admin.css">
                </head>
                <body>
                <div class="layout">
                  <nav class="sidebar">
                    <div class="logo">%s<small>Administration (local)</small></div>
                    %s
                    %s
                  </nav>
                  <main>
                    %s
                    %s
                  </main>
                </div>
                </body>
                </html>
                """.formatted(esc(title), esc(org), esc(org), menu(request), account(request), flash(request), content);
    }

    private static String account(Request request) {
        User user = request.user();
        if (user == null) {
            return "";
        }
        return "<div class=\"account\">" + esc(user.getDisplayName()) + "<small>" + esc(user.getRole().label())
                + " - " + esc(user.getUsername()) + "</small>"
                + Html.postButton("/logout", "Sign out", "small secondary", "") + "</div>";
    }

    private static String menu(Request request) {
        StringBuilder html = new StringBuilder();
        String section = "";
        for (Link link : MENU) {
            if (request.user() == null || !request.user().can(link.needs())) {
                continue;
            }
            if (!link.section().equals(section)) {
                section = link.section();
                html.append("<h4>").append(esc(section)).append("</h4>");
            }
            boolean active = isActive(request.path(), link);
            html.append("<a href=\"").append(link.href()).append("\"")
                    .append(active ? " class=\"active\"" : "").append(">")
                    .append(esc(link.label())).append("</a>");
        }
        return html.toString();
    }

    private static boolean isActive(String path, Link link) {
        if (link.href().equals("/")) {
            return path.equals("/");
        }
        return path.startsWith(link.href()) || path.startsWith(link.activePrefix());
    }

    private static String flash(Request request) {
        String message = request.param("flash");
        if (message.isEmpty()) {
            return "";
        }
        String kind = "error".equals(request.param("kind")) ? "error" : "success";
        String undo = "success".equals(kind) && "1".equals(request.param("undo"))
                ? " " + Html.postButton("/history/undo", "Undo", "small secondary", "") : "";
        return "<div class=\"flash " + kind + "\">" + esc(message) + undo + "</div>";
    }
}
