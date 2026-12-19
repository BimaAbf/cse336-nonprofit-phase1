package nonprofit.controller;

import nonprofit.core.DomainException;
import nonprofit.model.service.SessionManager;
import nonprofit.view.LoginView;

/** Sign-in and sign-out. The only pages that work without a session. */
public final class AuthController {

    private static final String COOKIE_FLAGS = "; Path=/; HttpOnly; SameSite=Strict";

    private final SessionManager sessions;

    public AuthController(SessionManager sessions) {
        this.sessions = sessions;
    }

    public void register(Router router) {
        router.get("/login", r -> r.user() != null ? Response.redirect("/")
                : Response.html(LoginView.render(r, safeNext(r.param("next")), "")));
        router.post("/login", this::signIn);
        router.post("/logout", r -> {
            sessions.signOut(r.cookie(SessionManager.COOKIE));
            return Response.redirect("/login", "You are signed out.", "success")
                    .withCookie(SessionManager.COOKIE + "=" + COOKIE_FLAGS + "; Max-Age=0");
        });
    }

    private Response signIn(Request request) {
        String next = safeNext(request.param("next"));
        try {
            String token = sessions.signIn(request.param("username"), request.param("password"));
            return Response.redirect(next).withCookie(SessionManager.COOKIE + "=" + token + COOKIE_FLAGS);
        } catch (DomainException e) {
            return Response.html(401, LoginView.render(request, next, e.getMessage()));
        }
    }

    /** Only redirect inside this site after signing in. */
    private static String safeNext(String next) {
        return next.startsWith("/") && !next.startsWith("//") && !next.startsWith("/\\") ? next : "/";
    }
}
