package nonprofit.model.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import nonprofit.core.DomainException;
import nonprofit.core.ValidationException;
import nonprofit.model.Role;
import nonprofit.model.User;
import nonprofit.model.repository.DataStore;
import nonprofit.patterns.observer.EventBus;
import nonprofit.patterns.observer.Events;
import nonprofit.security.PasswordHasher;

/** User accounts: sign-in check, creation, roles, activation and password resets. */
public class UserService {

    /** Accounts created when there are none yet. Fictitious, for the local demo only. */
    public static final List<String[]> DEFAULT_ACCOUNTS = List.of(
            new String[] {"admin", "Sample Administrator", "ADMIN", "Admin#2026"},
            new String[] {"staff", "Sample Staff Member", "STAFF", "Staff#2026"},
            new String[] {"viewer", "Sample Board Member", "VIEWER", "Viewer#2026"});

    private final DataStore store;
    private final EventBus bus;

    public UserService(DataStore store, EventBus bus) {
        this.store = store;
        this.bus = bus;
    }

    public void ensureDefaultAccounts() {
        if (store.users().count() == 0) {
            for (String[] account : DEFAULT_ACCOUNTS) {
                store.users().add(new User(account[0], account[1], Role.valueOf(account[2]),
                        PasswordHasher.hash(account[3])));
            }
        }
    }

    public List<User> list() {
        return store.users().all(Comparator.comparing(User::getUsername));
    }

    public User get(long userId) {
        return store.users().get(userId);
    }

    /** The active user with these credentials, if any. */
    public Optional<User> authenticate(String username, String password) {
        Optional<User> user = findByUsername(username);
        if (user.isPresent() && user.get().isActive() && PasswordHasher.matches(password, user.get().getPasswordHash())) {
            return user;
        }
        return Optional.empty();
    }

    public User create(String username, String displayName, Role role, String password) {
        String name = username == null ? "" : username.trim().toLowerCase();
        List<String> errors = new ArrayList<>();
        if (!name.matches("[a-z0-9._-]{3,30}")) {
            errors.add("Username: 3 to 30 letters, digits, '.', '_' or '-'.");
        } else if (findByUsername(name).isPresent()) {
            errors.add("Username '" + name + "' is already taken.");
        }
        if (displayName == null || displayName.isBlank()) {
            errors.add("Full name is required.");
        }
        errors.addAll(passwordProblems(password));
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        User user = store.users().add(new User(name, displayName.trim(), role, PasswordHasher.hash(password)));
        bus.publish(new Events.RecordChanged("User", user.getId(), "created as " + role.label(), name));
        return user;
    }

    public void changeRole(long userId, Role role) {
        User user = store.users().get(userId);
        if (user.getRole() == Role.ADMIN && role != Role.ADMIN) {
            requireAnotherActiveAdmin(user);
        }
        user.setRole(role);
        store.users().update(user);
        bus.publish(new Events.RecordChanged("User", userId, "role changed to " + role.label(), user.getUsername()));
    }

    public void setActive(long userId, boolean active) {
        User user = store.users().get(userId);
        if (!active && user.getRole() == Role.ADMIN) {
            requireAnotherActiveAdmin(user);
        }
        user.setActive(active);
        store.users().update(user);
        bus.publish(new Events.RecordChanged("User", userId, active ? "activated" : "deactivated", user.getUsername()));
    }

    public void resetPassword(long userId, String password) {
        List<String> errors = passwordProblems(password);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        User user = store.users().get(userId);
        user.setPasswordHash(PasswordHasher.hash(password));
        store.users().update(user);
        bus.publish(new Events.RecordChanged("User", userId, "password reset", user.getUsername()));
    }

    private Optional<User> findByUsername(String username) {
        String name = username == null ? "" : username.trim().toLowerCase();
        return store.users().where(u -> u.getUsername().equals(name)).stream().findFirst();
    }

    private void requireAnotherActiveAdmin(User user) {
        boolean another = store.users().any(u -> u.getId() != user.getId() && u.isActive() && u.getRole() == Role.ADMIN);
        if (!another) {
            throw new DomainException("At least one active Admin account must remain.");
        }
    }

    private static List<String> passwordProblems(String password) {
        if (password == null || password.length() < 8) {
            return List.of("Password: at least 8 characters.");
        }
        return List.of();
    }
}
