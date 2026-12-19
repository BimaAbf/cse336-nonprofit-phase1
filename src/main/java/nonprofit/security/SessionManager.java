package nonprofit.security;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import nonprofit.core.DomainException;
import nonprofit.model.User;
import nonprofit.model.service.UserService;

/**
 * Who is signed in. A successful sign-in gets a random token (kept in an HttpOnly cookie); the
 * token is looked up on every request. Sessions live in memory, end after 8 idle hours, and
 * five wrong passwords lock the username for five minutes.
 */
public class SessionManager {

    public static final String COOKIE = "np_session";
    private static final Duration IDLE_LIMIT = Duration.ofHours(8);
    private static final int MAX_FAILURES = 5;
    private static final Duration LOCK_TIME = Duration.ofMinutes(5);
    private static final SecureRandom RANDOM = new SecureRandom();

    private record Session(long userId, Instant lastSeen) {
    }

    private record Failures(int count, Instant lockedUntil) {
    }

    private final UserService users;
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final Map<String, Failures> failures = new ConcurrentHashMap<>();

    public SessionManager(UserService users) {
        this.users = users;
    }

    /** Check the credentials and return a new session token. */
    public String signIn(String username, String password) {
        String key = username == null ? "" : username.trim().toLowerCase();
        Failures previous = failures.get(key);
        if (previous != null && previous.lockedUntil() != null && Instant.now().isBefore(previous.lockedUntil())) {
            throw new DomainException("Too many wrong passwords. Try again in a few minutes.");
        }
        Optional<User> user = users.authenticate(key, password == null ? "" : password);
        if (user.isEmpty()) {
            int count = previous == null ? 1 : previous.count() + 1;
            failures.put(key, new Failures(count, count >= MAX_FAILURES ? Instant.now().plus(LOCK_TIME) : null));
            throw new DomainException("Wrong username or password.");
        }
        failures.remove(key);
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(user.get().getId(), Instant.now()));
        return token;
    }

    /** The active user behind a token, re-read each time so role changes apply at once. */
    public Optional<User> userFor(String token) {
        Session session = token == null || token.isEmpty() ? null : sessions.get(token);
        if (session == null) {
            return Optional.empty();
        }
        if (Instant.now().isAfter(session.lastSeen().plus(IDLE_LIMIT))) {
            sessions.remove(token);
            return Optional.empty();
        }
        User user;
        try {
            user = users.get(session.userId());
        } catch (RuntimeException e) {
            sessions.remove(token);
            return Optional.empty();
        }
        if (!user.isActive()) {
            sessions.remove(token);
            return Optional.empty();
        }
        sessions.put(token, new Session(session.userId(), Instant.now()));
        return Optional.of(user);
    }

    public void signOut(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }
}
