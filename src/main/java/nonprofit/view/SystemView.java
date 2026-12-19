package nonprofit.view;

import static nonprofit.view.Html.esc;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nonprofit.controller.Request;
import nonprofit.patterns.facade.NonProfitFacade.SystemOverview;

/** Admin page: settings, data file, table sizes, factory mappings, payment gateway and patterns. */
public final class SystemView {

    /** Where each design pattern lives and where to see it working. */
    private static final List<String[]> PATTERNS = List.of(
            new String[] {"MVC", "controller/, model/, view/", "Every page: FrontController, Router, controllers, views"},
            new String[] {"Singleton", "Configuration, EventBus", "This page's settings"},
            new String[] {"Factory", "DonationMethodFactory, ChannelFactory", "Record a donation; messages"},
            new String[] {"Strategy", "TaxDeductionStrategy, CommunicationStrategy, MatchingStrategy",
                "Donor page (deductible), messages, event page (matching)"},
            new String[] {"Observer", "EventBus, AuditLogObserver, Notifiers, DashboardCounters",
                "Audit log, dashboard counters, automatic messages"},
            new String[] {"Decorator", "MessageDecorator and its five decorators", "Outbox on the communication page"},
            new String[] {"State", "EventState: Planned, Open, Completed, Cancelled", "Event page: status buttons"},
            new String[] {"Template Method", "DocumentTemplate and four documents",
                "Receipt, tax statement, certificate, attendance report"},
            new String[] {"Adapter", "NilePayAdapter, PyramidCardAdapter, FacebookPageAdapter, XPostAdapter",
                "Card donations, social posts, the gateway switch below"},
            new String[] {"Command", "Command, CommandInvoker, MacroCommand and ten commands",
                "Undo button, Action history"},
            new String[] {"Facade", "NonProfitFacade, NonProfitFacadeImpl", "Every controller goes through it"},
            new String[] {"Proxy", "SecuredFacadeProxy", "Sign in as viewer or staff: refused actions"});

    private SystemView() {
    }

    private static String table(Map<String, ?> values, String left, String right) {
        return table(values, left, right, true);
    }

    private static String table(Map<String, ?> values, String left, String right, boolean codeKeys) {
        String rows = Html.rows(values.entrySet(), e -> "<tr><td>" + (codeKeys ? "<code>" + esc(e.getKey()) + "</code>"
                : esc(e.getKey())) + "</td><td>"
                + esc(String.valueOf(e.getValue())) + "</td></tr>", 2, "None.");
        return "<div class=\"table-wrap\"><table><tr><th>" + left + "</th><th>" + right + "</th></tr>" + rows + "</table></div>";
    }

    public static String render(Request request, SystemOverview s) {
        String gatewayForm = "<form method=\"post\" action=\"/admin/system/gateway\" class=\"inline-form\">"
                + "<select name=\"gateway\" aria-label=\"Payment gateway\">" + Html.options(s.paymentGateways(), s.currentGateway())
                + "</select> <button class=\"secondary\">Use this gateway</button></form>";
        String patterns = PATTERNS.stream().map(p -> "<tr><td><strong>" + esc(p[0]) + "</strong></td><td>" + esc(p[1])
                + "</td><td>" + esc(p[2]) + "</td></tr>").collect(Collectors.joining());
        String failures = s.observerFailures().isEmpty() ? "<p class=\"hint\">No observer failures since the start.</p>"
                : "<pre class=\"message\">" + esc(String.join("\n", s.observerFailures())) + "</pre>";
        return Layout.page(request, "System", """
                <h1>System</h1>
                <p class="subtitle">Java %s - data file <code>%s</code> (%s KB)</p>
                <h2>Payment gateway</h2>
                <p>Card and wallet gifts are charged through <strong>%s</strong>. %s</p>
                <p class="hint">Applies until the next restart; the default is <code>payment.gateway</code> in config/settings.properties.</p>
                <div class="grid-2">
                  <div><h2>Records</h2>%s</div>
                  <div><h2>Live event counters</h2>%s<h2>Observer failures</h2>%s</div>
                </div>
                <div class="grid-2">
                  <div><h2>Factory: donation processors</h2>%s</div>
                  <div><h2>Factory: channels</h2>%s</div>
                </div>
                <h2>Settings</h2>%s
                <h2>Design patterns in this system</h2>
                <div class="table-wrap"><table><tr><th>Pattern</th><th>Main classes</th><th>Where to see it</th></tr>%s</table></div>
                """.formatted(esc(s.javaVersion()), esc(s.dataFile()), s.dataFileBytes() < 0 ? "?" : (s.dataFileBytes() + 1023) / 1024,
                esc(s.paymentGateways().getOrDefault(s.currentGateway(), s.currentGateway())), gatewayForm,
                table(s.tableSizes(), "Table", "Rows", false), table(s.liveCounters(), "Event", "Count", false), failures,
                table(s.donationFactory(), "Processor", "Class"), table(s.channelFactory(), "Channel code", "Class"),
                table(s.settings(), "Setting", "Value"), patterns));
    }
}
