package nonprofit.model;

/** A staff account that can sign in to the admin pages. The password is stored only as a hash. */
public class User extends Entity {

    private static final long serialVersionUID = 1L;

    private String username = "";
    private String displayName = "";
    private String role = Role.VIEWER.name();
    private String passwordHash = "";
    private boolean active = true;

    public User() {
    }

    public User(String username, String displayName, Role role, String passwordHash) {
        this.username = username;
        this.displayName = displayName;
        this.role = role.name();
        this.passwordHash = passwordHash;
    }

    public String getUsername() { return username; }
    public String getDisplayName() { return displayName; }
    public Role getRole() { return Role.of(role); }
    public String getPasswordHash() { return passwordHash; }
    public boolean isActive() { return active; }

    public void setRole(Role role) { this.role = role.name(); }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setActive(boolean active) { this.active = active; }

    public boolean can(Permission permission) {
        return active && getRole().allows(permission);
    }
}
