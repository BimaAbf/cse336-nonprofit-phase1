package nonprofit.model;

import java.util.EnumSet;
import java.util.Set;

/** The three kinds of account and what each may do. */
public enum Role {
    ADMIN("Admin", EnumSet.allOf(Permission.class)),
    STAFF("Staff", EnumSet.of(Permission.VIEW, Permission.VIEW_PRIVATE, Permission.OPERATE)),
    VIEWER("Viewer", EnumSet.of(Permission.VIEW));

    private final String label;
    private final Set<Permission> permissions;

    Role(String label, Set<Permission> permissions) {
        this.label = label;
        this.permissions = permissions;
    }

    public String label() {
        return label;
    }

    public boolean allows(Permission permission) {
        return permissions.contains(permission);
    }

    public static Role of(String name) {
        for (Role role : values()) {
            if (role.name().equalsIgnoreCase(name)) {
                return role;
            }
        }
        throw new IllegalArgumentException("'" + name + "' is not a role");
    }
}
