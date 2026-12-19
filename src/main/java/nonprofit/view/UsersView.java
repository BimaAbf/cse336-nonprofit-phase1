package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nonprofit.controller.Request;
import nonprofit.model.Role;
import nonprofit.model.User;

/** Admin page: accounts, roles, activation and password resets. */
public final class UsersView {

    private UsersView() {
    }

    private static Map<String, String> roles() {
        Map<String, String> roles = new LinkedHashMap<>();
        Arrays.stream(Role.values()).forEach(r -> roles.put(r.name(), r.label()));
        return roles;
    }

    public static String render(Request request, List<User> users) {
        String rows = Html.rows(users, u -> "<tr><td><strong>" + esc(u.getUsername()) + "</strong><br><span class=\"hint\">"
                + esc(u.getDisplayName()) + "</span></td><td>"
                + "<form class=\"inline-form\" method=\"post\" action=\"/admin/users/" + u.getId() + "/role\">"
                + "<select name=\"role\">" + Html.options(roles(), u.getRole().name()) + "</select> "
                + "<button class=\"small secondary\">Change</button></form></td><td>" + Html.yesNo(u.isActive()) + " "
                + Html.postButton("/admin/users/" + u.getId() + "/active?active=" + !u.isActive(),
                        u.isActive() ? "Deactivate" : "Activate", "small secondary", "")
                + "</td><td><form class=\"inline-form\" method=\"post\" action=\"/admin/users/" + u.getId() + "/password\">"
                + "<input type=\"password\" name=\"password\" minlength=\"8\" placeholder=\"new password\" "
                + "autocomplete=\"new-password\" required> <button class=\"small secondary\">Reset</button></form></td></tr>",
                4, "No accounts.");
        return Layout.page(request, "Users and roles", """
                <h1>Users and roles</h1>
                <p class="subtitle">Who can sign in, and what each role may do.</p>
                %s
                <div class="table-wrap"><table><tr><th>Account</th><th>Role</th><th>Active</th><th>Password</th></tr>%s</table></div>
                <h2>New account</h2>
                <form method="post" action="/admin/users/new" class="stacked panel">
                  <label for="username">Username *</label><input id="username" type="text" name="username" required>
                  <label for="display_name">Full name *</label><input id="display_name" type="text" name="display_name" required>
                  <label for="role">Role *</label><select id="role" name="role">%s</select>
                  <label for="password">Password * <span class="hint">at least 8 characters</span></label>
                  <input id="password" type="password" name="password" minlength="8" autocomplete="new-password" required>
                  <p style="margin-top:12px"><button type="submit">Create account</button></p>
                </form>
                <h2>What each role may do</h2>
                <div class="table-wrap"><table>
                  <tr><th>Role</th><th>May do</th></tr>
                  <tr><td>Viewer</td><td>See dashboards, donations, events, volunteers and documents. No beneficiaries' personal data, no message log, no changes.</td></tr>
                  <tr><td>Staff</td><td>Everything a Viewer may do, plus beneficiaries and messages, and day-to-day work: record, register, assign, check in, send, undo.</td></tr>
                  <tr><td>Admin</td><td>Everything, plus deleting records, look-up tables and user accounts.</td></tr>
                </table></div>
                """.formatted(Html.patternNote("Proxy: every page talks to <code>SecuredFacadeProxy</code>, which has the same "
                        + "methods as the real <code>NonProfitFacade</code>. It checks the signed-in user's role first and only "
                        + "then passes the call on; a refused call never reaches the real facade."), rows,
                Html.options(roles(), Role.STAFF.name())));
    }
}
