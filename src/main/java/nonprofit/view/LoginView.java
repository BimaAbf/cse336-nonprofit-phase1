package nonprofit.view;

import nonprofit.controller.Request;
import nonprofit.patterns.singleton.classes.Configuration;

import static nonprofit.view.Html.esc;

/** The sign-in page (no menu: nobody is signed in yet). */
public final class LoginView {

    private LoginView() {
    }

    public static String render(Request request, String next, String error) {
        String org = Configuration.getInstance().get("organisation.name");
        String message = !error.isEmpty() ? "<div class=\"flash error\">" + esc(error) + "</div>"
                : request.param("flash").isEmpty() ? ""
                : "<div class=\"flash success\">" + esc(request.param("flash")) + "</div>";
        return """
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Sign in - %s</title>
                  <link rel="stylesheet" href="/static/admin.css">
                </head>
                <body class="login-page">
                  <main class="login-box">
                    <h1>%s</h1>
                    <p class="subtitle">Administration - please sign in</p>
                    %s
                    <form method="post" action="/login" class="stacked panel">
                      <input type="hidden" name="next" value="%s">
                      <label for="username">Username</label>
                      <input id="username" type="text" name="username" autocomplete="username" required autofocus>
                      <label for="password">Password</label>
                      <input id="password" type="password" name="password" autocomplete="current-password" required>
                      <p style="margin-top:14px"><button type="submit">Sign in</button></p>
                    </form>
                    <p class="hint">Local demo: the sample accounts are listed in README.md.</p>
                  </main>
                </body>
                </html>
                """.formatted(esc(org), esc(org), message, esc(next));
    }
}
