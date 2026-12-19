"""Optional helper (not part of the Java application): the one class diagram of the whole project.

    python tools/class_diagram.py

Writes docs/diagrams/class-diagram.puml (PlantUML source), .svg, and .png (rendered by the local
Chrome in headless mode). One frame per package; each pattern has its own package, so every frame
is one design pattern. Only the main classes and 1-3 key methods are shown.

Notation (Head First style):
  solid line + open arrow = association, dashed + open arrow = dependency,
  hollow triangle = generalization (dashed when realizing an interface),
  hollow diamond = aggregation (the class uses many functions of the other one).
"""
import subprocess
from pathlib import Path

from uml import Box, Diagram, Frame, Rel

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "docs" / "diagrams"
CHROME_PATHS = [Path(r"C:\Program Files\Google\Chrome\Application\chrome.exe"),
                Path(r"C:\Program Files (x86)\Google\Chrome\Application\chrome.exe"),
                Path(r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe")]

I = "interface"
A = "abstract"


def boxes():
    return [
        # ---- row 1: MVC controller and view, proxy, facade, command
        Box("FC", "FrontController", 40, 100, methods=["+ handle(exchange)"]),
        Box("RT", "Router", 40, 210, methods=["+ get(path, handler)", "+ dispatch(request): Response"]),
        Box("DC", "DonationController", 330, 100, methods=["+ register(router)"]),
        Box("DV", "DonationViews", 330, 210, methods=["+ list(request, ...): String", "+ form(request, ...): String"]),

        Box("SP", "SecuredFacadeProxy", 640, 250, attrs=["- real: NonProfitFacade", "- user: User"],
            methods=["- require(permission, what)"]),

        Box("NF", "NonProfitFacade", 920, 80, stereotype=I, kind=I,
            methods=["+ recordDonation(donation): Donation", "+ changeEventState(eventId, action)",
                     "+ undoLastAction(): String"]),
        Box("FI", "NonProfitFacadeImpl", 920, 250,
            methods=["+ recordDonation(donation): Donation", "+ undoLastAction(): String"]),

        Box("CI", "CommandInvoker", 1290, 90, methods=["+ run(command): Command", "+ undoLast(): String"]),
        Box("CM", "Command", 1560, 80, stereotype=I, kind=I, methods=["+ execute()", "+ undo()", "+ description(): String"]),
        Box("DD", "DeleteDonationCommand", 1420, 250, methods=["+ execute()", "+ undo()"]),
        Box("MC", "MacroCommand", 1640, 250, attrs=["- commands: List<Command>"], methods=["+ execute()", "+ undo()"]),

        # ---- row 2: model services and the singleton
        Box("DOC", "DocumentService", 40, 460, methods=["+ receipt(donationId): PrintedDocument"]),
        Box("CS", "CommunicationService", 500, 460, methods=["+ send(recipient, topic, subject, body)"]),
        Box("ES", "EventService", 950, 460, methods=["+ changeState(eventId, action): Event",
                                                     "+ register(eventId, name, ...)"]),
        Box("DS", "DonationService", 1500, 460, methods=["+ record(donation): Donation",
                                                         "+ deductionFor(donation): Deduction", "+ delete(donationId)"]),
        Box("CF", "Configuration", 1960, 460, attrs=["- instance: Configuration {static}"],
            methods=["+ getInstance(): Configuration {static}", "+ get(key): String"]),

        # ---- row 3: template method, decorator, state, observer, strategy
        Box("DT", "DocumentTemplate", 40, 630, kind=A, stereotype=A,
            methods=["+ generate(): PrintedDocument {final}", "# addBody(document) {abstract}"]),
        Box("DR", "DonationReceiptDocument", 40, 780, methods=["# addBody(document)"]),
        Box("TS", "TaxStatementDocument", 260, 780, methods=["# addBody(document)"]),

        Box("MS", "Message", 560, 630, stereotype=I, kind=I, methods=["+ render(): RenderedMessage"]),
        Box("TM", "TextMessage", 480, 770, methods=["+ render()"]),
        Box("MD", "MessageDecorator", 620, 770, kind=A, stereotype=A, attrs=["- wrapped: Message"],
            methods=["# decorate(inner)"]),
        Box("SD", "SignatureDecorator", 500, 930, methods=["# decorate(inner)"]),
        Box("BD", "BrandingDecorator", 690, 930, methods=["# decorate(inner)"]),

        Box("EV", "Event", 900, 630, methods=["+ state(): EventState", "+ changeState(next)", "+ complete()"]),
        Box("ST", "EventState", 1140, 630, stereotype=I, kind=I,
            methods=["+ open(event)", "+ complete(event)", "+ canRegister(): boolean"]),
        Box("PS", "PlannedState", 1110, 800, methods=["+ open(event)"]),
        Box("OS", "OpenState", 1250, 800, methods=["+ complete(event)"]),

        Box("EB", "EventBus", 1460, 630, methods=["+ subscribe(type, observer)", "+ publish(event)"]),
        Box("OB", "Observer", 1500, 770, stereotype=I, kind=I, methods=["+ update(event)"]),
        Box("AL", "AuditLogObserver", 1450, 900, methods=["+ update(event)"]),
        Box("DCO", "DashboardCounters", 1630, 900, methods=["+ update(event)"]),

        Box("TX", "TaxDeductionStrategy", 2010, 630, stereotype=I, kind=I,
            methods=["+ calculate(donation): Deduction"]),
        Box("FD", "FullDeductionStrategy", 1960, 780, methods=["+ calculate(donation)"]),
        Box("BA", "BenefitAdjustedStrategy", 2160, 780, methods=["+ calculate(donation)"]),

        # ---- row 4: adapter and factory
        Box("PG", "PaymentGateway", 1250, 1090, stereotype=I, kind=I,
            methods=["+ charge(amount, currency, note)"]),
        Box("NA", "NilePayAdapter", 1100, 1230, attrs=["- sdk: NilePaySdk"], methods=["+ charge(...)"]),
        Box("PA", "PyramidCardAdapter", 1320, 1230, attrs=["- api: PyramidCardApi"], methods=["+ charge(...)"]),
        Box("NS", "NilePaySdk", 1080, 1390, methods=["+ authorize(...): NilePayResponse"]),
        Box("PC", "PyramidCardApi", 1360, 1390, methods=["+ pay(fields): String"]),

        Box("DMF", "DonationMethodFactory", 1700, 1090, methods=["+ create(processor): DonationMethod"]),
        Box("DM", "DonationMethod", 1770, 1230, kind=A, stereotype=A, methods=["+ process(donation)"]),
        Box("OD", "OnlineDonationMethod", 1650, 1380, attrs=["- gateway: PaymentGateway"],
            methods=["+ process(donation)"]),
        Box("PD", "PledgeDonationMethod", 1900, 1380, methods=["+ process(donation)"]),

        Box("KEY", "How to read this diagram", 40, 1110, kind="note", attrs=[
            "Each frame is one package; every pattern has its own",
            "package under nonprofit.patterns (mvc = controller + view),",
            "split into interfaces/ (interfaces + abstract classes)",
            "and classes/ (concrete classes).",
            "",
            "solid line, open arrow     association (has a field)",
            "dashed line, open arrow    dependency (creates / calls)",
            "solid line, triangle       extends a class",
            "dashed line, triangle      implements an interface",
            "hollow diamond             aggregation (uses many methods)",
            "",
            "A request: FrontController -> Router -> controller ->",
            "SecuredFacadeProxy (checks the role) -> NonProfitFacadeImpl",
            "-> services / commands -> pattern classes.",
            "EventBus is also a Singleton (getInstance())."]),
    ]


def rels():
    return [
        # MVC
        Rel("FC", "RT", "assoc", "dispatch"),
        Rel("DC", "RT", "depends", "routes", src_side="left", dst_side="right"),
        Rel("DC", "DV", "depends", "render"),
        Rel("DC", "NF", "assoc", "uses"),
        # Proxy + Facade
        Rel("SP", "NF", "implements", src_side="top", dst_side="bottom"),
        Rel("FI", "NF", "implements", src_side="top", dst_side="bottom"),
        Rel("SP", "NF", "assoc", "real", src_side="right", dst_side="left"),
        Rel("FI", "DOC", "aggregates", src_side="bottom", dst_side="top", mid=370),
        Rel("FI", "CS", "aggregates", src_side="bottom", dst_side="top", mid=390),
        Rel("FI", "ES", "aggregates", src_side="bottom", dst_side="top", mid=410),
        Rel("FI", "DS", "aggregates", src_side="bottom", dst_side="top", mid=390),
        Rel("FI", "CI", "assoc", "commands", src_side="right", dst_side="left"),
        # Command
        Rel("CI", "CM", "assoc", "history *", src_side="right", dst_side="left"),
        Rel("DD", "CM", "implements"),
        Rel("MC", "CM", "implements"),
        Rel("MC", "CM", "assoc", "", dst_mult="*", src_side="right", dst_side="right", mid=1880),
        Rel("DD", "DS", "assoc", "receiver", src_side="bottom", dst_side="top", mid=420),
        # Singleton
        Rel("DS", "CF", "depends", "settings", src_side="right", dst_side="left", src_t=0.3, dst_t=0.3),
        # Template Method
        Rel("DOC", "DT", "depends", "creates"),
        Rel("DR", "DT", "extends"),
        Rel("TS", "DT", "extends"),
        # Decorator
        Rel("CS", "MS", "depends", "render()"),
        Rel("TM", "MS", "implements"),
        Rel("MD", "MS", "implements"),
        Rel("MD", "MS", "assoc", "wraps", src_side="right", dst_side="right", mid=830),
        Rel("SD", "MD", "extends"),
        Rel("BD", "MD", "extends"),
        # State
        Rel("ES", "EV", "assoc", "", src_side="bottom", dst_side="top"),
        Rel("EV", "ST", "assoc", "state"),
        Rel("PS", "ST", "implements"),
        Rel("OS", "ST", "implements"),
        # Observer
        Rel("ES", "EB", "assoc", "publish", src_side="bottom", dst_side="top", mid=585),
        Rel("DS", "EB", "assoc", "", src_side="bottom", dst_side="top", mid=585),
        Rel("EB", "OB", "assoc", "", dst_mult="*"),
        Rel("AL", "OB", "implements"),
        Rel("DCO", "OB", "implements"),
        # Strategy
        Rel("DS", "TX", "depends", "forRule()", src_side="bottom", dst_side="top", mid=582),
        Rel("FD", "TX", "implements"),
        Rel("BA", "TX", "implements"),
        # Factory
        Rel("DS", "DMF", "assoc", "methods", src_side="right", dst_side="top", src_t=0.7, dst_t=0.5),
        Rel("DMF", "DM", "depends", "creates"),
        Rel("OD", "DM", "extends"),
        Rel("PD", "DM", "extends"),
        # Adapter
        Rel("OD", "PG", "assoc", "gateway", src_side="left", dst_side="right", mid=1620),
        Rel("NA", "PG", "implements"),
        Rel("PA", "PG", "implements"),
        Rel("NA", "NS", "assoc", "adaptee"),
        Rel("PA", "PC", "assoc", "adaptee"),
    ]


FRAMES = [
    Frame("mvc  (controller + view)", ["FC", "RT", "DC", "DV"]),
    Frame("proxy", ["SP"]),
    Frame("facade", ["NF", "FI"]),
    Frame("command", ["CI", "CM", "DD", "MC"]),
    Frame("model.service", ["DOC", "CS", "ES", "DS"]),
    Frame("singleton", ["CF"]),
    Frame("template", ["DT", "DR", "TS"]),
    Frame("decorator", ["MS", "TM", "MD", "SD", "BD"]),
    Frame("state", ["EV", "ST", "PS", "OS"]),
    Frame("observer", ["EB", "OB", "AL", "DCO"]),
    Frame("strategy", ["TX", "FD", "BA"]),
    Frame("adapter", ["PG", "NA", "PA", "NS", "PC"]),
    Frame("factory", ["DMF", "DM", "OD", "PD"]),
]


def diagram():
    return Diagram("class-diagram", "Non-profit management system - class diagram (one package per pattern)",
                   boxes(), rels(), 2390, 1480, FRAMES)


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
    d = diagram()
    (OUT / f"{d.name}.puml").write_text(d.puml(), encoding="utf-8")
    svg = OUT / f"{d.name}.svg"
    svg.write_text(d.svg(), encoding="utf-8")
    render_png(svg, d.width, d.height)
    print("wrote", svg.relative_to(ROOT), f"({d.width} x {d.height})")


if __name__ == "__main__":
    main()
