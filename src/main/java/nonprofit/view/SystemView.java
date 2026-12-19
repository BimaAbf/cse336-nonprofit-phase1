package nonprofit.view;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nonprofit.controller.Request;
import nonprofit.patterns.facade.interfaces.NonProfitFacade.SystemOverview;

import static nonprofit.view.Html.esc;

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
            new String[] {"Adapter", "NilePayAdapter, PyramidCardAdapter", "Card donations, the gateway switch below"},
            new String[] {"Command", "Command, CommandInvoker, MacroCommand and five commands",
                "Undo button, Action history"},
            new String[] {"Facade", "NonProfitFacade, NonProfitFacadeImpl", "Every controller goes through it"},
            new String[] {"Proxy", "SecuredFacadeProxy", "Sign in as viewer or staff: refused actions"});

    private SystemView() {
    }

    private static String table(Map<String, ?> values, String left, String right) {
        String rows = Html.rows(values.entrySet(), e -> "<tr><td>" + esc(e.getKey()) + "</td><td>"
                + esc(String.valueOf(e.getValue())) + "</td></tr>", 2, "None.");
        return "<div class=\"table-wrap\"><table><tr><th>" + left + "</th><th>" + right + "</th></tr>" + rows + "</table></div>";
    }

    public static String render(Request request, SystemOverview s) {
        String gatewayForm = "<form method=\"post\" action=\"/admin/system/gateway\" class=\"inline-form\">"
                + "<select name=\"gateway\" aria-label=\"Payment gateway\">" + Html.options(s.paymentGateways(), s.currentGateway())
                + "</select> <button class=\"secondary\">Use this gateway</button></form>";
        String patterns = PATTERNS.stream().map(p -> "<tr><td><strong>" + esc(p[0]) + "</strong></td><td>" + esc(p[1])
                + "</td><td>" + esc(p[2]) + "</td></tr>").collect(Collectors.joining());
        return Layout.page(request, "System", """
                <h1>System</h1>
                <h2>Payment gateway</h2>
                <p>Card and wallet gifts are charged through <strong>%s</strong>. %s</p>
                <p class="hint">Applies until the next restart; the default is <code>payment.gateway</code> in config/settings.properties.</p>
                <div class="grid-2">
                  <div><h2>Records</h2>%s</div>
                  <div><h2>Live event counters</h2>%s</div>
                </div>
                <h2>Design patterns in this system</h2>
                <div class="table-wrap"><table><tr><th>Pattern</th><th>Main classes</th><th>Where to see it</th></tr>%s</table></div>
                """.formatted(esc(s.paymentGateways().getOrDefault(s.currentGateway(), s.currentGateway())), gatewayForm,
                table(s.tableSizes(), "Table", "Rows"), table(s.liveCounters(), "Event", "Count"), patterns));
    }
}
