package nonprofit.model.service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import nonprofit.core.DomainException;
import nonprofit.model.User;

/**
 * Who is signed in. A successful sign-in gets a random token (kept in an HttpOnly cookie) that
 * is looked up on every request. Sessions live in memory until sign-out or a server restart.
 */
public class SessionManager {

    public static final String COOKIE = "np_session";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserService users;
    private final Map<String, Long> sessions = new ConcurrentHashMap<>();

    public SessionManager(UserService users) {
        this.users = users;
    }

    /** Check the credentials and return a new session token. */
    public String signIn(String username, String password) {
        String name = username == null ? "" : username.trim().toLowerCase();
        User user = users.authenticate(name, password == null ? "" : password)
                .orElseThrow(() -> new DomainException("Wrong username or password."));
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, user.getId());
        return token;
    }

    /** The active user behind a token, re-read each time so role changes apply at once. */
    public Optional<User> userFor(String token) {
        Long userId = token == null ? null : sessions.get(token);
        if (userId == null) {
            return Optional.empty();
        }
        try {
            User user = users.get(userId);
            if (user.isActive()) {
                return Optional.of(user);
            }
        } catch (RuntimeException e) {
            // the account was deleted: fall through and end the session
        }
        sessions.remove(token);
        return Optional.empty();
    }

    public void signOut(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }
}
