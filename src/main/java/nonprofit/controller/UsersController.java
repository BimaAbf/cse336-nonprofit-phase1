package nonprofit.controller;

import nonprofit.model.Role;
import nonprofit.patterns.facade.interfaces.NonProfitFacade;
import nonprofit.view.UsersView;

/** Admin page: user accounts and their roles (only Admin accounts get past the Proxy). */
public final class UsersController {

    private final FacadeSource facades;

    public UsersController(FacadeSource facades) {
        this.facades = facades;
    }

    private NonProfitFacade facade(Request request) {
        return facades.forRequest(request);
    }

    public void register(Router router) {
        router.get("/admin/users", r -> Response.html(UsersView.render(r, facade(r).users())));
        router.post("/admin/users/new", r -> {
            String username = facade(r).createUser(r.param("username"), r.param("display_name"),
                    Role.of(r.param("role")), r.param("password")).getUsername();
            return Response.redirect("/admin/users", "Account '" + username + "' created.", "success");
        });
        router.post("/admin/users/{id}/role", r -> {
            Role role = Role.of(r.param("role"));
            facade(r).changeUserRole(r.id("id"), role);
            return Response.redirect("/admin/users", "Role changed to " + role.label() + ".", "success");
        });
        router.post("/admin/users/{id}/active", r -> {
            boolean active = Boolean.parseBoolean(r.param("active"));
            facade(r).setUserActive(r.id("id"), active);
            return Response.redirect("/admin/users", active ? "Account activated." : "Account deactivated.", "success");
        });
        router.post("/admin/users/{id}/password", r -> {
            facade(r).resetUserPassword(r.id("id"), r.param("password"));
            return Response.redirect("/admin/users", "Password reset.", "success");
        });
    }
}
