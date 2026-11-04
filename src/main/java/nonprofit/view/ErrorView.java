package nonprofit.view;

import nonprofit.controller.Request;

/** Shown for unknown pages and records (404) or invalid requests (400). */
public final class ErrorView {

    private ErrorView() {
    }

    public static String render(Request request, String message) {
        return Layout.page(request, "Not available", """
                <h1>Not available</h1>
                <p class="subtitle">%s</p>
                <a class="btn secondary" href="/">Back to the dashboard</a>
                """.formatted(Html.esc(message)));
    }
}
