"""Optional helper (not part of the Java application): class diagrams of the Phase 2 patterns.

    python tools/diagrams_phase2.py [name ...]

Writes docs/phase2/diagrams/<name>.puml (PlantUML source), <name>.svg, and <name>.png (rendered
by the local Chrome in headless mode). Same drawing code and notation as tools/diagrams.py:
  solid line + open arrow = association, dashed + open arrow = dependency,
  hollow triangle = generalization (dashed when realizing an interface),
  filled diamond = composition (creates and owns), hollow diamond = aggregation.
"""
import subprocess
import sys
from pathlib import Path

from uml import Box, Diagram, Rel

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "docs" / "phase2" / "diagrams"
CHROME_PATHS = [Path(r"C:\Program Files\Google\Chrome\Application\chrome.exe"),
                Path(r"C:\Program Files (x86)\Google\Chrome\Application\chrome.exe"),
                Path(r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe")]


def state():
    boxes = [
        Box("Service", "EventService", 30, 70, stereotype="Client",
            methods=["+ changeState(eventId, action): Event", "+ restoreState(eventId, status): Event",
                     "+ register(eventId, name, email, phone)", "+ setAttendance(regId, attended)"]),
        Box("Event", "Event", 470, 70, stereotype="Context",
            attrs=["- status: String", "- title: String", "- startAt: LocalDateTime"],
            methods=["+ state(): EventState", "+ changeState(EventState)", "+ open()", "+ postpone()",
                     "+ complete()", "+ cancel()", "+ requireRegistrationOpen()", "+ requireCheckIn()"]),
        Box("State", "EventState", 960, 70, stereotype="interface", kind="interface",
            methods=["+ open(Event)", "+ postpone(Event)", "+ complete(Event)", "+ cancel(Event)",
                     "+ canRegister(): boolean", "+ canCheckIn(): boolean", "+ canAssignVolunteers(): boolean",
                     "+ canLogHours(): boolean", "+ transitions(): List<Transition>"]),
        Box("States", "EventStates", 1420, 70, stereotype="shared state objects",
            attrs=["+ PLANNED: EventState {static}", "+ OPEN: EventState {static}",
                   "+ COMPLETED: EventState {static}", "+ CANCELLED: EventState {static}"],
            methods=["+ of(String status): EventState {static}", "+ labels(): Map {static}"]),
        Box("Planned", "PlannedState", 640, 430, attrs=["open -> Open", "cancel -> Cancelled"],
            methods=["+ open(Event)", "+ cancel(Event)"]),
        Box("Open", "OpenState", 880, 430, attrs=["complete -> Completed", "postpone -> Planned",
                                                  "cancel -> Cancelled"],
            methods=["+ complete(Event)", "+ postpone(Event)", "+ cancel(Event)"]),
        Box("Completed", "CompletedState", 1140, 430, attrs=["final: every move refused", "check-in and hours allowed"],
            methods=["+ canCheckIn(): true", "+ canLogHours(): true"]),
        Box("Cancelled", "CancelledState", 1420, 430, attrs=["postpone -> Planned (reinstate)"],
            methods=["+ postpone(Event)"]),
        Box("Note", "How a transition happens", 30, 330, kind="note", attrs=[
            "1. EventService calls event.complete()",
            "2. Event delegates: state().complete(this)",
            "3. OpenState calls event.changeState(COMPLETED)",
            "4. A refused move throws DomainException",
            "   (e.g. 'A completed event is final')",
            "The event page shows only the buttons",
            "that state().transitions() allows."]),
    ]
    rels = [
        Rel("Service", "Event", "assoc", "calls"),
        Rel("Event", "State", "assoc", "current state", "", "1"),
        Rel("States", "State", "depends", "of(status)", "", "", "left", "right"),
        Rel("Event", "States", "depends", "looks up", "", "", "top", "top", mid=48),
    ] + [Rel(k, "State", "implements", "", "", "", "top", "bottom", mid=390)
         for k in ("Planned", "Open", "Completed", "Cancelled")]
    return Diagram("state", "State - the event lifecycle (nonprofit.patterns.state)", boxes, rels, 1800, 640)


def template_method():
    boxes = [
        Box("Service", "DocumentService", 30, 70, stereotype="Client",
            methods=["+ receipt(donationId): PrintedDocument", "+ taxStatement(donorId, year)",
                     "+ volunteerCertificate(volunteerId)", "+ attendanceReport(eventId)"]),
        Box("Template", "DocumentTemplate", 470, 70, stereotype="AbstractClass", kind="abstract",
            methods=["+ generate(): PrintedDocument {final}  <- template method",
                     "# kind(): String {abstract}", "# documentNumber(): String {abstract}",
                     "# title(): String {abstract}", "# addRecipient(doc) {abstract}",
                     "# addBody(doc) {abstract}", "# addTotals(doc) {abstract}",
                     "# checkIssuable()  hook", "# issueDate(): LocalDate  hook",
                     "# closingMessage(): String  hook", "# notes(): List<String>  hook",
                     "# needsSignature(): boolean  hook", "- addLetterhead(doc)", "- addSignature(doc)",
                     "- addFooter(doc)"]),
        Box("Doc", "PrintedDocument", 1060, 70, stereotype="product",
            attrs=["- kind, number, title: String", "- lines: List<Line>", "- table: List<String[]>",
                   "- totals: List<Line>"],
            methods=["+ paragraph(text)", "+ fact(label, value)", "+ table(columns, emptyText)",
                     "+ row(values...)", "+ total(label, value)"]),
        Box("View", "DocumentView", 1060, 370, stereotype="MVC view",
            methods=["+ render(PrintedDocument, backHref) {static}"]),
        Box("Receipt", "DonationReceiptDocument", 120, 560, attrs=["- receipt: Receipt"],
            methods=["# addRecipient(doc)", "# addBody(doc)", "# addTotals(doc)", "# notes()"]),
        Box("Tax", "TaxStatementDocument", 420, 560, attrs=["- statement: TaxStatement"],
            methods=["# addRecipient(doc)", "# addBody(doc)", "# addTotals(doc)", "# notes()"]),
        Box("Cert", "VolunteerCertificateDocument", 720, 560, attrs=["- record: ServiceRecord"],
            methods=["# checkIssuable()", "# addBody(doc)", "# addTotals(doc)", "# closingMessage()"]),
        Box("Report", "AttendanceReportDocument", 1060, 560, attrs=["- sheet: AttendanceSheet"],
            methods=["# addBody(doc)", "# addTotals(doc)", "# needsSignature(): false"]),
    ]
    rels = [
        Rel("Service", "Template", "depends", "generate()"),
        Rel("Template", "Doc", "composes", "creates and fills", "", "1"),
        Rel("View", "Doc", "depends", "reads", "", "", "top", "bottom"),
    ] + [Rel(k, "Template", "extends", "", "", "", "top", "bottom", mid=520)
         for k in ("Receipt", "Tax", "Cert", "Report")]
    return Diagram("template-method", "Template Method - printable documents (nonprofit.patterns.template)",
                   boxes, rels, 1460, 760)


def adapter_payment():
    boxes = [
        Box("Factory", "DonationMethodFactory", 30, 70, stereotype="Factory (Phase 1)",
            attrs=["- gateways: PaymentGateways"], methods=["+ create(processor): DonationMethod"]),
        Box("Client", "OnlineDonationMethod", 30, 300, stereotype="Client",
            attrs=["- gateway: PaymentGateway"], methods=["+ process(Donation): ProcessingResult"]),
        Box("Gateways", "PaymentGateways", 420, 70, stereotype="registry",
            attrs=["- byCode: Map<String, PaymentGateway>"],
            methods=["+ current(): PaymentGateway", "+ get(code): PaymentGateway", "+ names(): Map"]),
        Box("Target", "PaymentGateway", 470, 300, stereotype="interface", kind="interface",
            methods=["+ name(): String", "+ charge(amount, currency, description): PaymentResult"]),
        Box("Result", "PaymentResult", 960, 300, stereotype="record",
            attrs=["approved: boolean", "transactionId: String", "message: String"]),
        Box("Nile", "NilePayAdapter", 330, 520, stereotype="Adapter", attrs=["- sdk: NilePaySdk", "- merchantId: String"],
            methods=["+ charge(...): PaymentResult", "  pounds -> piasters, code -> result"]),
        Box("Pyramid", "PyramidCardAdapter", 720, 520, stereotype="Adapter", attrs=["- api: PyramidCardApi"],
            methods=["+ charge(...): PaymentResult", "  fields map, 'APPROVED|ref' -> result"]),
        Box("NileSdk", "NilePaySdk", 330, 760, stereotype="Adaptee (simulated vendor SDK)",
            methods=["+ authorize(merchantId, long piasters,", "            currency, memo): NilePayResponse"]),
        Box("PyrApi", "PyramidCardApi", 720, 760, stereotype="Adaptee (simulated vendor client)",
            attrs=["- apiKey: String"], methods=["+ pay(Map<String,String>): String"]),
        Box("NileResp", "NilePayResponse", 30, 760, stereotype="record (vendor type)",
            attrs=["responseCode: int", "transactionRef: String", "responseText: String"]),
    ]
    rels = [
        Rel("Factory", "Client", "depends", "creates", "", "", "bottom", "top"),
        Rel("Factory", "Gateways", "aggregates", "", "", "1"),
        Rel("Gateways", "Target", "aggregates", "2 adapters", "", "*", "bottom", "top"),
        Rel("Client", "Target", "assoc", "charge(...)", "", "1"),
        Rel("Target", "Result", "depends", "returns"),
        Rel("Nile", "Target", "implements", "", "", "", "top", "bottom", mid=480),
        Rel("Pyramid", "Target", "implements", "", "", "", "top", "bottom", mid=480),
        Rel("Nile", "NileSdk", "assoc", "authorize(...)", "", "1"),
        Rel("Pyramid", "PyrApi", "assoc", "pay(fields)", "", "1"),
        Rel("NileSdk", "NileResp", "depends", "returns"),
    ]
    return Diagram("adapter-payment", "Adapter - payment gateways for card gifts "
                   "(nonprofit.patterns.adapter.payment, nonprofit.vendor.payment)", boxes, rels, 1260, 900)


def adapter_social():
    boxes = [
        Box("Service", "CommunicationService", 30, 70, stereotype="Client",
            methods=["+ send(recipient, topic, ...): List<Message>", "+ postSocial(platforms, text)"]),
        Box("Factory", "ChannelFactory", 520, 70, stereotype="Factory (Phase 1)",
            attrs=["- products: Map<String, BiFunction>"],
            methods=["+ create(code): Channel", "+ supports(code): boolean"]),
        Box("Target", "Channel", 520, 300, stereotype="Target", kind="abstract",
            attrs=["- code: String", "# outbox: Outbox"],
            methods=["+ send(address, subject, body): DeliveryResult {abstract}"]),
        Box("Email", "EmailChannel", 20, 540, methods=["+ send(...)"]),
        Box("Sms", "SmsChannel", 210, 540, methods=["+ send(...)"]),
        Box("WhatsApp", "WhatsAppChannel", 390, 540, methods=["+ send(...)"]),
        Box("Facebook", "FacebookPageAdapter", 620, 540, stereotype="Adapter",
            attrs=["- client: FacebookGraphClient", "- pageId, accessToken: String"],
            methods=["+ send(...): DeliveryResult", "  GraphResponse -> DeliveryResult"]),
        Box("X", "XPostAdapter", 1000, 540, stereotype="Adapter", attrs=["- client: XApiClient"],
            methods=["+ send(...): DeliveryResult", "  shortens to 280 characters,",
                     "  XApiException -> failed result"]),
        Box("Graph", "FacebookGraphClient", 620, 800, stereotype="Adaptee (simulated vendor client)",
            methods=["+ publishPagePost(pageId, message,", "        accessToken): GraphResponse"]),
        Box("XApi", "XApiClient", 1000, 800, stereotype="Adaptee (simulated vendor client)",
            attrs=["- bearerToken: String"], methods=["+ createPost(text): long", "  throws XApiException"]),
        Box("Outbox", "Outbox", 1040, 300, methods=["+ write(channel, to, fields)", "+ tail(n): List<String>"]),
    ]
    rels = [
        Rel("Service", "Factory", "assoc", "create(code)", "", "1"),
        Rel("Factory", "Target", "depends", "creates", "", "", "bottom", "top"),
        Rel("Service", "Target", "depends", "send(...)", "", "", "bottom", "left"),
        Rel("Target", "Outbox", "assoc", "writes", "", "1"),
    ] + [Rel(k, "Target", "extends", "", "", "", "top", "bottom", mid=500)
         for k in ("Email", "Sms", "WhatsApp", "Facebook", "X")] + [
        Rel("Facebook", "Graph", "assoc", "publishPagePost(...)", "", "1"),
        Rel("X", "XApi", "assoc", "createPost(text)", "", "1"),
    ]
    return Diagram("adapter-social", "Adapter - social networks behind the Channel class "
                   "(nonprofit.patterns.adapter.social, nonprofit.vendor.social)", boxes, rels, 1400, 940)


def command():
    boxes = [
        Box("Client", "NonProfitFacadeImpl", 30, 70, stereotype="Client",
            methods=["+ changeEventState(id, action)", "+ assignVolunteer(eventId, volunteerId, key)",
                     "+ deleteDonation(id)", "+ checkInEveryone(eventId)", "+ sendEventReminder(eventId)",
                     "+ undoLastAction(): String"]),
        Box("Invoker", "CommandInvoker", 520, 70, stereotype="Invoker",
            attrs=["- history: Deque<Slot>  (last 100)"],
            methods=["+ run(Command): Command", "+ undoLast(): String", "+ nextUndo(): Optional<String>",
                     "+ history(): List<HistoryEntry>"]),
        Box("Command", "Command", 1000, 70, stereotype="interface", kind="interface",
            methods=["+ execute()", "+ undo()", "+ description(): String", "+ isUndoable(): boolean"]),
        Box("Macro", "MacroCommand", 1420, 70, stereotype="MacroCommand",
            attrs=["- commands: List<Command>"],
            methods=["+ execute()  all, rolls back on failure", "+ undo()  in reverse order"]),
        Box("State", "ChangeEventStateCommand", 380, 400, attrs=["- eventId, action", "- before: String"],
            methods=["+ execute()", "+ undo()  restoreState(before)"]),
        Box("Assign", "AssignVolunteerCommand", 720, 400, attrs=["- assignment: VolunteerAssignment"],
            methods=["+ execute()", "+ undo()  unassign(id)"]),
        Box("Delete", "DeleteDonationCommand", 1040, 400, attrs=["- deleted: Donation (copy)"],
            methods=["+ execute()", "+ undo()  restore(copy)"]),
        Box("Remind", "SendEventReminderCommand", 1340, 400, attrs=["- log: List<Message>"],
            methods=["+ execute()", "+ isUndoable(): false"]),
        Box("Events", "EventService", 380, 650, stereotype="Receiver",
            methods=["+ changeState(id, action)", "+ restoreState(id, status)"]),
        Box("Volunteers", "VolunteerService", 720, 650, stereotype="Receiver",
            methods=["+ assign(eventId, volunteerId, key)", "+ unassign(assignmentId)"]),
        Box("Donations", "DonationService", 1040, 650, stereotype="Receiver",
            methods=["+ delete(id)", "+ restore(Donation)"]),
        Box("Communication", "CommunicationService", 1340, 650, stereotype="Receiver",
            methods=["+ sendEventReminder(eventId)"]),
        Box("Note", "Six more ConcreteCommands", 30, 400, kind="note", attrs=[
            "RegisterAttendeeCommand", "SetAttendanceCommand", "LogHoursCommand",
            "MarkDonationReceivedCommand", "RecordDistributionCommand",
            "(each with execute() and undo())", "",
            "'Mark everyone present' =", "MacroCommand of SetAttendanceCommands"]),
    ]
    rels = [
        Rel("Client", "Invoker", "assoc", "run(new ...Command)", "", "1"),
        Rel("Client", "Command", "depends", "creates", "", "", "top", "top", mid=48),
        Rel("Invoker", "Command", "aggregates", "history", "", "*"),
        Rel("Macro", "Command", "implements", "", "", "", "left", "right"),
        Rel("Macro", "Command", "aggregates", "steps", "", "1..*", "bottom", "bottom", mid=250),
    ] + [Rel(k, "Command", "implements", "", "", "", "top", "bottom", mid=350)
         for k in ("State", "Assign", "Delete", "Remind")] + [
        Rel("State", "Events", "assoc", "receiver", "", "1"),
        Rel("Assign", "Volunteers", "assoc", "receiver", "", "1"),
        Rel("Delete", "Donations", "assoc", "receiver", "", "1"),
        Rel("Remind", "Communication", "assoc", "receiver", "", "1"),
    ]
    return Diagram("command", "Command - undoable actions and the action history (nonprofit.patterns.command)",
                   boxes, rels, 1780, 790)


def facade():
    boxes = [
        Box("Event", "EventController", 30, 70, stereotype="Client", methods=["+ register(Router)"]),
        Box("Donation", "DonationController", 30, 200, stereotype="Client", methods=["+ register(Router)"]),
        Box("Others", "Seven more controllers", 30, 470, kind="note", attrs=[
            "Crud, Dashboard, Volunteer,", "Beneficiary, Communication,", "Lookup, History, Users, Admin",
            "No controller imports a service,", "the DataStore or a command."]),
        Box("Source", "FacadeSource", 390, 70, stereotype="interface", kind="interface",
            methods=["+ forRequest(Request): NonProfitFacade"]),
        Box("Facade", "NonProfitFacade", 390, 250, stereotype="interface  (Facade)", kind="interface",
            methods=["+ eventOverview(id, strategy): EventOverview", "+ registerAttendee(...)",
                     "+ donorOverview(id): DonorOverview", "+ recordDonation(Donation)",
                     "+ sendAnnouncement(audience, ...): Delivery", "+ auditLog(action, search)",
                     "+ undoLastAction(): String", "... about 50 page-level operations"]),
        Box("Impl", "NonProfitFacadeImpl", 390, 560, stereotype="Facade",
            attrs=["- the subsystems below (passed in by App)"],
            methods=["+ eventOverview(...)  = EventService + VolunteerService", "      + DataStore look-ups",
                     "+ checkInEveryone(...)  = MacroCommand", "      run by CommandInvoker"]),
        Box("Proxy", "SecuredFacadeProxy", 30, 330, stereotype="Proxy (next diagram)",
            attrs=["- real: NonProfitFacade", "- user: User"]),
        Box("Events", "EventService", 1000, 60, stereotype="subsystem",
            methods=["+ registrations(eventId)", "+ attendanceSheet(eventId)"]),
        Box("Volunteers", "VolunteerService", 1000, 196, stereotype="subsystem",
            methods=["+ suggest(eventId, strategy)"]),
        Box("Donations", "DonationService", 1000, 295, stereotype="subsystem",
            methods=["+ record(Donation)", "+ deductionFor(Donation)"]),
        Box("Beneficiaries", "BeneficiaryService", 1000, 411, stereotype="subsystem",
            methods=["+ impactByNeed()"]),
        Box("Communication", "CommunicationService", 1000, 510, stereotype="subsystem",
            methods=["+ send(recipient, ...)"]),
        Box("Documents", "DocumentService", 1000, 609, stereotype="subsystem",
            methods=["+ receipt(donationId)"]),
        Box("Users", "UserService", 1000, 708, stereotype="subsystem",
            methods=["+ create(username, ...)"]),
        Box("Store", "DataStore", 1000, 807, stereotype="subsystem",
            methods=["+ donors(), events(), ...", "+ lookupNames(table)"]),
        Box("Invoker", "CommandInvoker", 1000, 923, stereotype="subsystem",
            methods=["+ run(Command)", "+ undoLast()"]),
    ]
    rels = [
        Rel("Event", "Source", "assoc", "facades", "", "1"),
        Rel("Donation", "Source", "assoc", "", "", "1", "right", "left"),
        Rel("Source", "Facade", "depends", "returns", "", "", "bottom", "top"),
        Rel("Impl", "Facade", "implements", "", "", "", "top", "bottom"),
        Rel("Proxy", "Facade", "implements", "", "", "", "right", "left", dst_t=0.6),
        Rel("Impl", "Store", "aggregates", "", "", "1", "right", "left"),
        Rel("Impl", "Invoker", "aggregates", "", "", "1", "right", "left"),
    ] + [Rel("Impl", k, "assoc", "", "", "1", "right", "left")
         for k in ("Events", "Volunteers", "Donations", "Beneficiaries", "Communication", "Documents", "Users")]
    return Diagram("facade", "Facade - one entry point for the controllers (nonprofit.facade)",
                   boxes, rels, 1300, 1060)


def proxy():
    boxes = [
        Box("App", "App", 30, 280, stereotype="composition root",
            attrs=["+ facade: NonProfitFacade", "+ sessions: SessionManager"],
            methods=["+ router(): Router", "  FacadeSource = request ->",
                     "    new SecuredFacadeProxy(facade, request.user())"]),
        Box("Controller", "EventController", 30, 70, stereotype="Client",
            methods=["- facade(Request): NonProfitFacade", "+ register(Router)"]),
        Box("Subject", "NonProfitFacade", 520, 70, stereotype="interface  (Subject)", kind="interface",
            methods=["+ eventOverview(id, strategy)", "+ changeEventState(id, action): Event",
                     "+ deleteDonation(id): long", "+ beneficiaryOverview(id)", "+ users(): List<User>",
                     "... same methods on both sides"]),
        Box("Real", "NonProfitFacadeImpl", 330, 520, stereotype="RealSubject",
            methods=["+ changeEventState(id, action): Event", "+ deleteDonation(id): long", "+ ..."]),
        Box("Proxy", "SecuredFacadeProxy", 760, 520, stereotype="Proxy (protection)",
            attrs=["- real: NonProfitFacade", "- user: User"],
            methods=["+ changeEventState(id, action): Event", "    require(OPERATE, ...) then real....",
                     "+ deleteDonation(id): long", "    require(DELETE, ...) then real....",
                     "- require(Permission, what)"]),
        Box("User", "User", 1250, 520, attrs=["- username: String", "- role: String", "- passwordHash: String",
                                              "- active: boolean"],
            methods=["+ getRole(): Role", "+ can(Permission): boolean"]),
        Box("Role", "Role", 1250, 780, stereotype="enumeration",
            attrs=["ADMIN, STAFF, VIEWER", "- permissions: Set<Permission>"], methods=["+ allows(Permission)"]),
        Box("Permission", "Permission", 900, 800, stereotype="enumeration",
            attrs=["VIEW, VIEW_PRIVATE, OPERATE,", "DELETE, ADMINISTER"]),
        Box("Denied", "AccessDeniedException", 470, 800, stereotype="exception",
            methods=["Router: 403 page or error message"]),
        Box("Sessions", "SessionManager", 1250, 70, attrs=["- sessions: Map<token, Session>",
                                                           "- failures: Map<username, Failures>"],
            methods=["+ signIn(username, password): String", "+ userFor(token): Optional<User>",
                     "+ signOut(token)"]),
    ]
    rels = [
        Rel("App", "Proxy", "depends", "creates per request", "", "", "bottom", "left", src_t=0.2, dst_t=0.85),
        Rel("Controller", "Subject", "assoc", "calls", "", "1", "right", "left"),
        Rel("App", "Real", "composes", "facade", "", "1", "bottom", "left", src_t=0.6),
        Rel("Real", "Subject", "implements", "", "", "", "top", "bottom", mid=470),
        Rel("Proxy", "Subject", "implements", "", "", "", "top", "bottom", mid=470),
        Rel("Proxy", "Real", "assoc", "real", "", "1", "left", "right"),
        Rel("Proxy", "User", "assoc", "signed-in user", "", "1"),
        Rel("User", "Role", "assoc", "role", "", "1"),
        Rel("Role", "Permission", "aggregates", "", "", "*", "left", "right"),
        Rel("Proxy", "Denied", "depends", "throws", "", "", "bottom", "top"),
        Rel("Sessions", "User", "depends", "finds", "", "", "bottom", "top", src_t=0.6, dst_t=0.6),
        Rel("App", "Sessions", "composes", "", "", "1", "right", "bottom", src_t=0.25, dst_t=0.15),
    ]
    return Diagram("proxy", "Proxy - role checks in front of the facade (nonprofit.patterns.proxy)",
                   boxes, rels, 1640, 940)


def architecture():
    boxes = [
        Box("Browser", "Browser", 30, 70, kind="note", attrs=["admin pages", "session cookie"]),
        Box("Front", "FrontController", 250, 70, stereotype="MVC front controller",
            methods=["+ handle(HttpExchange)", "  sign-in check, Request.user"]),
        Box("Router", "Router", 640, 70, methods=["+ dispatch(Request): Response", "  403 / 404 / error flash"]),
        Box("Controllers", "Controllers  nonprofit.controller", 980, 70, kind="package", attrs=[
            "Auth, Dashboard, Crud, Donation, Event,", "Volunteer, Beneficiary, Communication,",
            "Lookup, History, Users, Admin"]),
        Box("Views", "Views  nonprofit.view", 980, 390, kind="package", attrs=[
            "Layout, CrudViews, EventView,", "DocumentView, HistoryView, UsersView,", "AuditView, SystemView ..."]),
        Box("Proxy", "SecuredFacadeProxy", 560, 300, stereotype="Proxy", methods=["role check, then pass on"]),
        Box("Facade", "NonProfitFacadeImpl", 560, 460, stereotype="Facade", methods=["page-level operations"]),
        Box("Services", "Services  nonprofit.model.service", 980, 520, kind="package", attrs=[
            "Donation, Event, Volunteer, Beneficiary,", "Communication, Document, Lookup, Record,",
            "Dashboard, User"]),
        Box("Patterns", "Patterns  nonprofit.patterns", 30, 300, kind="package", attrs=[
            "Phase 1: strategy, observer, decorator,", "         factory, singleton",
            "Phase 2: state, template, adapter,", "         command, proxy  (+ facade)"]),
        Box("Store", "DataStore", 560, 640, methods=["data/nonprofit.dat"]),
    ]
    rels = [
        Rel("Browser", "Front", "assoc", "HTTP"),
        Rel("Front", "Router", "assoc", "dispatch"),
        Rel("Router", "Controllers", "assoc", "handler"),
        Rel("Controllers", "Views", "depends", "render", "", "", "bottom", "top", src_t=0.75, dst_t=0.75),
        Rel("Controllers", "Proxy", "assoc", "FacadeSource", "", "", "bottom", "right", src_t=0.3, dst_t=0.3),
        Rel("Proxy", "Facade", "assoc", "real", "", "", "bottom", "top"),
        Rel("Facade", "Services", "assoc", "calls", "", "", "right", "left"),
        Rel("Facade", "Store", "assoc", "", "", "", "bottom", "top"),
        Rel("Services", "Patterns", "depends", "use", "", "", "bottom", "bottom", mid=760),
    ]
    return Diagram("architecture", "Phase 2 architecture - request flow through the Proxy and the Facade",
                   boxes, rels, 1360, 790)


DIAGRAMS = [architecture, state, template_method, adapter_payment, adapter_social, command, facade, proxy]


def render_png(svg_path, width, height):
    chrome = next((p for p in CHROME_PATHS if p.exists()), None)
    if chrome is None:
        print("  no Chrome/Edge found: PNG skipped")
        return
    subprocess.run([str(chrome), "--headless=new", "--disable-gpu", "--hide-scrollbars",
                    f"--window-size={width},{height}", "--force-device-scale-factor=1.5",
                    f"--screenshot={svg_path.with_suffix('.png')}", svg_path.as_uri()],
                   check=True, capture_output=True)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    only = set(sys.argv[1:])
    for build in DIAGRAMS:
        diagram = build()
        if only and diagram.name not in only:
            continue
        (OUT / f"{diagram.name}.puml").write_text(diagram.puml(), encoding="utf-8")
        svg = OUT / f"{diagram.name}.svg"
        svg.write_text(diagram.svg(), encoding="utf-8")
        render_png(svg, diagram.width, diagram.height)
        print("wrote", diagram.name)


if __name__ == "__main__":
    main()
