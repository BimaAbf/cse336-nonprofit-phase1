"""Optional helper (not part of the Java application): builds every class diagram.

    python tools/diagrams.py

Writes docs/diagrams/<name>.puml (PlantUML source), <name>.svg and <name>.png (rendered by the
local Chrome through Playwright). Boxes are placed by hand so the drawings stay readable.
"""
import sys
from pathlib import Path

from uml import Box, Diagram, Rel

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "docs" / "diagrams"


def lookup(key, name, x, y, extra=None):
    attrs = ["- code: String", "- name: String", "- nameAr: String", "- active: boolean"]
    return Box(key, name, x, y, stereotype="look-up table", attrs=attrs + ([extra] if extra else []),
               fill="#f1f7f6")


def domain():
    boxes = [
        Box("Donor", "Donor", 30, 60, attrs=[
            "- fullName: String", "- donorType: String", "- email: String", "- phone: String",
            "- preferredLanguage: String", "- preferredChannel: String",
            "- consentEmail: boolean", "- consentSms: boolean", "- consentWhatsapp: boolean"]),
        Box("Donation", "Donation", 390, 60, attrs=[
            "- amount: BigDecimal", "- currency: String", "- status: Pledged|Received",
            "- donationDate: LocalDate", "- reference: String", "- inKindDescription: String",
            "- benefitValue: BigDecimal", "- receiptNo: String"]),
        lookup("DonationType", "DonationType", 760, 60, "- extra = taxRule"),
        lookup("PaymentMethod", "PaymentMethod", 760, 245, "- extra = processor"),
        Box("Message", "Message", 1080, 60, attrs=[
            "- recipientKind: String", "- recipientName: String", "- address: String",
            "- topic: String", "- subject: String", "- body: String", "- status: String",
            "- trackingId: String"]),
        lookup("Channel", "CommunicationChannel", 1420, 60, "- extra = kind (direct|social)"),
        Box("Recipient", "Recipient", 1420, 280, stereotype="record (value object)", attrs=[
            "kind, id, name, email, phone,", "language, consents: Set<String>"],
            methods=["+ accepts(channel): boolean", "+ addressFor(channel): String",
                     "+ of(Donor|Volunteer|Beneficiary|", "     EventRegistration) {static}"]),
        Box("Volunteer", "Volunteer", 30, 480, attrs=[
            "- fullName: String", "- email: String", "- phone: String", "- status: String",
            "- availability: String", "- preferredLanguage: String", "- consent...: boolean"],
            methods=["+ availableDays(): Set<String>"]),
        Box("Assignment", "VolunteerAssignment", 390, 480, attrs=[
            "- matchStrategy: String", "- matchScore: BigDecimal", "- hours: BigDecimal",
            "- assignedAt: LocalDateTime"]),
        Box("Event", "Event", 760, 480, attrs=[
            "- title: String", "- status: Planned|Open|Completed|Cancelled",
            "- startAt: LocalDateTime", "- location: String", "- capacity: int",
            "- ticketPrice: BigDecimal"], methods=["+ weekday(): String"]),
        Box("Registration", "EventRegistration", 1200, 480, attrs=[
            "- attendeeName: String", "- attendeeEmail: String", "- attendeePhone: String",
            "- ticketCode: String", "- attended: boolean"]),
        lookup("Skill", "Skill", 390, 760),
        lookup("EventType", "EventType", 980, 790),
        Box("Beneficiary", "Beneficiary", 1240, 740, attrs=[
            "- fullName: String", "- phone: String", "- householdSize: int", "- district: String",
            "- preferredLanguage: String", "- consentSms: boolean"]),
        lookup("NeedCategory", "NeedCategory", 1240, 960),
        Box("Distribution", "Distribution", 1580, 740, attrs=[
            "- item: String", "- quantity: int", "- unitValue: BigDecimal",
            "- distributedOn: LocalDate"], methods=["+ totalValue(): BigDecimal"]),
        Box("Note", "All classes extend Entity (id)", 30, 975, kind="note", attrs=[
            "Look-up rows are LookupItem objects in", "one Repository per LookupTable;",
            "'extra' holds the table's own column."]),
    ]
    rels = [
        Rel("Donor", "Donation", "assoc", "makes", "1", "0..*"),
        Rel("Donation", "DonationType", "assoc", "", "0..*", "1", "right", "left"),
        Rel("Donation", "PaymentMethod", "assoc", "", "0..*", "1", "right", "left"),
        Rel("Message", "Channel", "assoc", "sent via", "0..*", "1"),
        Rel("Recipient", "Message", "depends", "addressed to", "", "", "left", "right"),
        Rel("Volunteer", "Assignment", "assoc", "", "1", "0..*"),
        Rel("Assignment", "Event", "assoc", "", "0..*", "1"),
        Rel("Event", "Registration", "composes", "", "1", "0..*"),
        Rel("Volunteer", "Skill", "assoc", "has", "0..*", "0..*", "bottom", "left"),
        Rel("Event", "Skill", "assoc", "requires", "0..*", "0..*", "bottom", "right"),
        Rel("Event", "EventType", "assoc", "", "0..*", "1", "bottom", "top", mid=750),
        Rel("Beneficiary", "NeedCategory", "assoc", "", "0..*", "1", "bottom", "top"),
        Rel("Beneficiary", "Distribution", "composes", "receives", "1", "0..*"),
    ]
    return Diagram("domain-class-diagram", "Domain class diagram - Nour Community Foundation (package nonprofit.model)",
                   boxes, rels, 1860, 1090)


def strategy_communication():
    boxes = [
        Box("Service", "CommunicationService", 30, 70, stereotype="Context", attrs=[
            "- strategies: Map<String, CommunicationStrategy>", "- channels: ChannelFactory"],
            methods=["+ send(recipient, topic, subject, body,", "       urgent, context): List<Message>",
                     "+ sendTemplate(recipient, topic, urgent, context)"]),
        Box("Strategy", "CommunicationStrategy", 600, 70, stereotype="interface", kind="interface",
            methods=["+ selectChannels(Recipient, boolean urgent): List<String>",
                     "+ decorate(Message, Recipient, String channel): Message"]),
        Box("Donor", "DonorCommunicationStrategy", 30, 350, attrs=[
            "preferred channel if consented", "branding, signature,", "tracking on email, unsubscribe"],
            methods=["+ selectChannels(...)", "+ decorate(...)"]),
        Box("Volunteer", "VolunteerCommunicationStrategy", 340, 350, attrs=[
            "urgent: WhatsApp / SMS first", "otherwise email", "signature (coordinator)"],
            methods=["+ selectChannels(...)", "+ decorate(...)"]),
        Box("Beneficiary", "BeneficiaryCommunicationStrategy", 680, 350, attrs=[
            "SMS only, with consent", "Arabic, no branding,", "no tracking (privacy)"],
            methods=["+ selectChannels(...)", "+ decorate(...)"]),
        Box("Attendee", "AttendeeCommunicationStrategy", 1030, 350, attrs=[
            "email, else SMS", "branding + tracking", ""],
            methods=["+ selectChannels(...)", "+ decorate(...)"]),
        Box("Note", "How the Context picks", 1110, 70, kind="note", attrs=[
            "strategy = strategies.get(recipient.kind())", "kind = donor | volunteer |",
            "       beneficiary | attendee", "codes = strategy.selectChannels(...)",
            "msg = strategy.decorate(...).render()"]),
    ]
    rels = [Rel("Service", "Strategy", "aggregates", "one per kind", "", "4")] + [
        Rel(k, "Strategy", "implements", "", "", "", "top", "bottom", mid=300)
        for k in ("Donor", "Volunteer", "Beneficiary", "Attendee")]
    return Diagram("strategy-communication", "Strategy - communication per recipient type "
                   "(nonprofit.patterns.strategy.communication)", boxes, rels, 1440, 520)


def strategy_tax():
    boxes = [
        Box("Service", "DonationService", 30, 70, stereotype="Context",
            methods=["+ deductionFor(Donation): Deduction", "+ receipt(long id): Receipt",
                     "+ taxStatement(long donorId, int year)"]),
        Box("Strategy", "TaxDeductionStrategy", 560, 70, stereotype="interface", kind="interface",
            attrs=["BY_RULE: Map<String, TaxDeductionStrategy>"],
            methods=["+ calculate(Donation): Deduction", "+ forRule(String rule) {static}"]),
        Box("Deduction", "Deduction", 1010, 70, stereotype="record",
            attrs=["deductible: BigDecimal", "explanation: String"]),
        Box("Full", "FullDeductionStrategy", 30, 330, attrs=["deductible = amount"],
            methods=["+ calculate(donation)"]),
        Box("InKind", "InKindAppraisalStrategy", 340, 330,
            attrs=["deductible = appraised value,", "0 until an appraisal ref exists"],
            methods=["+ calculate(donation)"]),
        Box("Benefit", "BenefitAdjustedStrategy", 700, 330,
            attrs=["deductible = amount - benefit", "(e.g. gala dinner value)"],
            methods=["+ calculate(donation)"]),
        Box("Note", "Selected from the look-up table", 30, 500, kind="note", attrs=[
            "DonationType.extra (tax rule) = full | in_kind | benefit",
            "TaxDeductionStrategy.forRule(rule) -> BY_RULE.get(rule)",
            "The admin changes a rule on the Look-up tables page, no code change."]),
    ]
    rels = [Rel("Service", "Strategy", "depends", "forRule(rule)"),
            Rel("Strategy", "Deduction", "depends", "returns")] + [
        Rel(k, "Strategy", "implements", "", "", "", "top", "bottom", mid=280)
        for k in ("Full", "InKind", "Benefit")]
    return Diagram("strategy-tax", "Strategy - tax-deductible amount per donation type "
                   "(nonprofit.patterns.strategy.tax)", boxes, rels, 1180, 610)


def strategy_matching():
    boxes = [
        Box("Service", "VolunteerService", 30, 70, methods=["+ suggest(eventId, strategyKey)",
                                                             "+ assign(eventId, volunteerId, key)"]),
        Box("Matcher", "VolunteerMatcher", 400, 70, stereotype="Context",
            attrs=["+ STRATEGIES: Map<String, MatchingStrategy>", "- strategy: MatchingStrategy"],
            methods=["+ setStrategy(MatchingStrategy)", "+ rank(volunteers, event, limit): List<Match>"]),
        Box("Strategy", "MatchingStrategy", 930, 70, stereotype="interface", kind="interface",
            methods=["+ key(): String", "+ label(): String", "+ score(Volunteer, Event): Score"]),
        Box("Match", "Match", 400, 330, stereotype="record",
            attrs=["volunteer: Volunteer", "score: BigDecimal", "reasons: List<String>"]),
        Box("Skill", "SkillMatchStrategy", 720, 380, attrs=["% of required skills"],
            methods=["+ score(volunteer, event)"]),
        Box("Availability", "AvailabilityMatchStrategy", 1000, 380, attrs=["100 if free on event day"],
            methods=["+ score(volunteer, event)"]),
        Box("Balanced", "BalancedMatchStrategy", 1310, 380,
            attrs=["- skills: MatchingStrategy", "- availability: MatchingStrategy",
                   "60 % skills + 40 % day"], methods=["+ score(volunteer, event)"]),
    ]
    rels = [
        Rel("Service", "Matcher", "assoc", "owns"),
        Rel("Matcher", "Strategy", "aggregates", "current strategy", "", "1"),
        Rel("Matcher", "Match", "depends", "creates", "", "", "bottom", "top"),
        Rel("Skill", "Strategy", "implements", "", "", "", "top", "bottom", mid=320),
        Rel("Availability", "Strategy", "implements", "", "", "", "top", "bottom", mid=320),
        Rel("Balanced", "Strategy", "implements", "", "", "", "top", "bottom", mid=320),
        Rel("Balanced", "Availability", "assoc", "reuses", "", "", "bottom", "bottom", mid=570),
        Rel("Balanced", "Skill", "assoc", "reuses", "", "", "bottom", "bottom", mid=595),
    ]
    return Diagram("strategy-matching", "Strategy - volunteer matching, chosen on the event page "
                   "(nonprofit.patterns.strategy.matching)", boxes, rels, 1690, 630)


def observer():
    boxes = [
        Box("Publishers", "Publishers (model.service)", 20, 60, kind="note", attrs=[
            "DonationService     -> DonationReceived, PledgeRecorded",
            "RecordService       -> RecordChanged, EventUpdated",
            "EventService        -> AttendeeRegistered",
            "VolunteerService    -> VolunteerAssigned, HoursLogged",
            "BeneficiaryService  -> DistributionRecorded",
            "LookupService       -> RecordChanged",
            "each calls bus.publish(new Events.X(...))"]),
        Box("Wiring", "ObserverWiring.wire() subscribes", 1120, 60, kind="note", attrs=[
            "DomainEvent          -> AuditLogObserver",
            "DomainEvent          -> DashboardCounters",
            "DonationReceived     -> DonorThankYouNotifier",
            "AttendeeRegistered   -> TicketConfirmationNotifier",
            "EventUpdated         -> EventChangeNotifier",
            "VolunteerAssigned    -> VolunteerAssignmentNotifier",
            "DistributionRecorded -> DistributionNotifier"]),
        Box("Bus", "EventBus", 560, 300, stereotype="Subject, Singleton", attrs=[
            "- instance: EventBus {static}",
            "- observers: Map<Class, List<Observer>>"], methods=[
            "+ getInstance(): EventBus {static}", "+ subscribe(type, Observer)",
            "+ unsubscribe(type, Observer)", "+ publish(DomainEvent)"]),
        Box("Observer", "Observer", 1240, 340, stereotype="interface", kind="interface",
            methods=["+ update(DomainEvent)"]),
        Box("DomainEvent", "DomainEvent", 140, 330, stereotype="interface", kind="interface",
            methods=["+ occurredAt(): LocalDateTime", "+ describe(): String", "+ name(): String"]),
        Box("Received", "DonationReceived", 20, 560, stereotype="record",
            attrs=["donationId, donorId,", "amount: BigDecimal"]),
        Box("Updated", "EventUpdated", 220, 560, stereotype="record",
            attrs=["eventId, title,", "changes: List<Change>"]),
        Box("Others", "Other Events.* records", 20, 700, kind="note", attrs=[
            "RecordChanged, PledgeRecorded,", "AttendeeRegistered, VolunteerAssigned,",
            "HoursLogged, DistributionRecorded"]),
        Box("Audit", "AuditLogObserver", 560, 580, attrs=["- audit: Repository<AuditEntry>"],
            methods=["+ update(event)"]),
        Box("Counters", "DashboardCounters", 880, 580, attrs=["- counts: Map<String, Integer>",
                                                              "- amountReceived: BigDecimal"],
            methods=["+ update(event)", "+ counts()", "+ amountReceived()"]),
        Box("Thanks", "DonorThankYouNotifier", 560, 820, methods=["+ update(event)"]),
        Box("Ticket", "TicketConfirmationNotifier", 800, 820, methods=["+ update(event)"]),
        Box("Change", "EventChangeNotifier", 1080, 820, methods=["+ update(event)"]),
        Box("Assign", "VolunteerAssignmentNotifier", 1290, 820, methods=["+ update(event)"]),
        Box("Dist", "DistributionNotifier", 1560, 820, methods=["+ update(event)"]),
        Box("Comm", "CommunicationService", 1000, 990, methods=["+ sendTemplate(recipient, topic, ...)"]),
    ]
    rels = [
        Rel("Received", "DomainEvent", "implements", "", "", "", "top", "bottom", mid=525),
        Rel("Updated", "DomainEvent", "implements", "", "", "", "top", "bottom", mid=525),
        Rel("Bus", "Observer", "aggregates", "notifies", "", "0..*"),
        Rel("Bus", "DomainEvent", "depends", "publish(event)", "", "", "left", "right"),
        Rel("Publishers", "Bus", "depends", "publish()", "", "", "bottom", "top", src_t=0.75),
    ]
    for key in ("Audit", "Counters"):
        rels.append(Rel(key, "Observer", "implements", "", "", "", "top", "bottom", mid=540))
    for key in ("Thanks", "Ticket", "Change", "Assign", "Dist"):
        rels.append(Rel(key, "Observer", "implements", "", "", "", "top", "bottom", mid=780))
        rels.append(Rel(key, "Comm", "depends", "", "", "", "bottom", "top", mid=960, dst_t=0.5))
    return Diagram("observer", "Observer - the EventBus notifies observers of domain events "
                   "(nonprofit.patterns.observer)", boxes, rels, 1830, 1080)


def decorator():
    boxes = [
        Box("Message", "Message", 520, 70, stereotype="interface (Component)", kind="interface",
            methods=["+ render(): RenderedMessage", "+ topic(): String", "+ context(): Map"]),
        Box("Rendered", "RenderedMessage", 1180, 70, stereotype="record",
            attrs=["subject: String", "body: String", "decorators: List<String>",
                   "metadata: Map<String, String>"]),
        Box("Text", "TextMessage", 180, 330, stereotype="ConcreteComponent",
            attrs=["- topic: String", "- subject: String", "- body: String", "- context: Map"],
            methods=["+ render()"]),
        Box("Decorator", "MessageDecorator", 700, 330, stereotype="abstract Decorator", kind="abstract",
            attrs=["- wrapped: Message"],
            methods=["+ render() {final}: calls wrapped.render()",
                     "# decorate(inner, metadata) {abstract}"]),
        Box("Branding", "BrandingDecorator", 30, 600, attrs=["org name in subject", "+ header"],
            methods=["# decorate(...)"]),
        Box("Arabic", "ArabicTranslationDecorator", 280, 600,
            attrs=["Arabic template above", "the English text"], methods=["# decorate(...)"]),
        Box("Signature", "SignatureDecorator", 590, 600, attrs=["- signer: String"],
            methods=["# decorate(...)"]),
        Box("Tracking", "TrackingDecorator", 850, 600, attrs=["tracking link,", "metadata tracking_id"],
            methods=["# decorate(...)"]),
        Box("Unsub", "UnsubscribeFooterDecorator", 1100, 600, attrs=["'reply STOP' consent line"],
            methods=["# decorate(...)"]),
        Box("Strategy", "CommunicationStrategy", 1200, 340, stereotype="client",
            methods=["+ decorate(message, recipient, channel)"]),
        Box("Example", "Donor email built at run time", 30, 70, kind="note", attrs=[
            "new UnsubscribeFooterDecorator(", "  new TrackingDecorator(", "    new SignatureDecorator(",
            "      new BrandingDecorator(", "        [Arabic(] new TextMessage(...)", "      ), signer)))"]),
    ]
    rels = [
        Rel("Text", "Message", "implements", "", "", "", "top", "bottom", mid=270),
        Rel("Decorator", "Message", "implements", "", "", "", "top", "bottom", mid=270),
        Rel("Decorator", "Message", "aggregates", "wraps", "", "1", "top", "right", src_t=0.85, dst_t=0.8),
        Rel("Message", "Rendered", "depends", "returns"),
        Rel("Strategy", "Decorator", "depends", "stacks", "", "", "left", "right"),
    ] + [Rel(k, "Decorator", "extends", "", "", "", "top", "bottom", mid=550)
         for k in ("Branding", "Arabic", "Signature", "Tracking", "Unsub")]
    return Diagram("decorator", "Decorator - message extras stacked at run time "
                   "(nonprofit.patterns.decorator)", boxes, rels, 1560, 740)


def factory():
    boxes = [
        Box("DonationService", "DonationService", 30, 80, stereotype="client",
            methods=["+ record(Donation)"]),
        Box("DMF", "DonationMethodFactory", 310, 70, stereotype="Factory",
            attrs=["- PRODUCTS: Map<String, Supplier> {static}", "- mapping: Map<String, String>"],
            methods=["+ create(processor): DonationMethod", "+ processors(): Set<String>"]),
        Box("DM", "DonationMethod", 800, 70, stereotype="abstract Product", kind="abstract",
            methods=["+ validate(Donation): List<String>", "# extraChecks(Donation)",
                     "+ process(Donation): ProcessingResult"]),
        Box("Config1", "config/settings.properties", 1210, 70, kind="note", attrs=[
            "factory.donation.online=OnlineDonationMethod", "factory.donation.cheque=ChequeDonationMethod",
            "factory.donation.offline=OfflineDonationMethod", "factory.donation.in_kind=InKindDonationMethod",
            "factory.donation.pledge=PledgeDonationMethod", "key = PaymentMethod processor (look-up)"]),
        Box("Online", "OnlineDonationMethod", 30, 340, attrs=["-> Received, SIM-TXN ref"],
            methods=["+ process(d)"]),
        Box("Cheque", "ChequeDonationMethod", 320, 340, attrs=["needs cheque no.", "-> Pledged"],
            methods=["+ process(d)"]),
        Box("Offline", "OfflineDonationMethod", 610, 340, attrs=["cash / transfer", "-> Received"],
            methods=["+ process(d)"]),
        Box("InKind", "InKindDonationMethod", 900, 340, attrs=["needs description", "-> Received"],
            methods=["+ process(d)"]),
        Box("Pledge", "PledgeDonationMethod", 1190, 340, attrs=["promise", "-> Pledged"],
            methods=["+ process(d)"]),
        Box("CommService", "CommunicationService", 30, 580, stereotype="client",
            methods=["+ send(recipient, ...)"]),
        Box("CF", "ChannelFactory", 340, 570, stereotype="Factory",
            attrs=["- PRODUCTS: Map<String, BiFunction> {static}", "- mapping: Map<String, String>",
                   "- outbox: Outbox"],
            methods=["+ supports(code): boolean", "+ create(code): Channel"]),
        Box("Channel", "Channel", 850, 580, stereotype="abstract Product", kind="abstract",
            methods=["+ code(): String", "+ send(address, subject, body): DeliveryResult"]),
        Box("Outbox", "Outbox", 1340, 580, attrs=["data/outbox.txt"], methods=["+ write(channel, to, fields)"]),
        Box("Email", "EmailChannel", 340, 830, methods=["+ send(...)"]),
        Box("Sms", "SmsChannel", 570, 830, attrs=["160-char segments"], methods=["+ send(...)"]),
        Box("WhatsApp", "WhatsAppChannel", 810, 830, methods=["+ send(...)"]),
        Box("Social", "SocialMediaChannel", 1050, 830, attrs=["facebook, x"], methods=["+ send(...)"]),
    ]
    rels = [
        Rel("DonationService", "DMF", "depends", "create()"),
        Rel("DMF", "DM", "depends", "creates"),
        Rel("DMF", "Config1", "depends", "reads", "", "", "top", "top", mid=45, src_t=0.8, dst_t=0.2),
        Rel("CommService", "CF", "depends", "create()"),
        Rel("CF", "Channel", "depends", "creates"),
        Rel("Channel", "Outbox", "assoc", "writes"),
    ] + [Rel(k, "DM", "extends", "", "", "", "top", "bottom", mid=300)
         for k in ("Online", "Cheque", "Offline", "InKind", "Pledge")] + [
        Rel(k, "Channel", "extends", "", "", "", "top", "bottom", mid=790)
        for k in ("Email", "Sms", "WhatsApp", "Social")]
    return Diagram("factory", "Factory - configuration-driven creation of donation methods and channels "
                   "(nonprofit.patterns.factory)", boxes, rels, 1640, 950)


def singleton():
    boxes = [
        Box("Config", "Configuration", 60, 80, stereotype="Singleton", attrs=[
            "- instance: Configuration {static, volatile}", "- values: Properties"], methods=[
            "- Configuration()", "+ getInstance(): Configuration {static}", "+ get(key): String",
            "+ set(key, value)", "+ withPrefix(prefix): Map", "+ currency(): String",
            "+ dataDir(): Path", "+ reload()"]),
        Box("Bus", "EventBus", 560, 80, stereotype="Singleton", attrs=[
            "- instance: EventBus {static, volatile}", "- observers: Map<Class, List<Observer>>"],
            methods=["- EventBus()", "+ getInstance(): EventBus {static}", "+ subscribe(type, observer)",
                     "+ unsubscribe(type, observer)", "+ publish(event)"]),
        Box("Note", "getInstance(): double-checked locking", 1020, 80, kind="note", attrs=[
            "Configuration local = instance;", "if (local == null) {",
            "  synchronized (Configuration.class) {", "    local = instance;",
            "    if (local == null) {", "      instance = local = new Configuration();",
            "  } }", "}", "return local;"]),
        Box("Factories", "DonationMethodFactory, ChannelFactory", 30, 470,
            methods=["read factory.* mapping"]),
        Box("Decorators", "Branding/Signature/Tracking decorators", 400, 470,
            methods=["read organisation.*"]),
        Box("App", "App (composition root) + services", 790, 470,
            methods=["EventBus.getInstance()", "bus.publish(event)"]),
    ]
    rels = [
        Rel("Factories", "Config", "depends", "getInstance()", "", "", "top", "bottom"),
        Rel("Decorators", "Config", "depends", "getInstance()", "", "", "top", "bottom"),
        Rel("App", "Bus", "depends", "getInstance()", "", "", "top", "bottom"),
        Rel("Config", "Config", "assoc", "instance", "", "1", "right", "right", mid=480,
            src_t=0.15, dst_t=0.3),
        Rel("Bus", "Bus", "assoc", "instance", "", "1", "right", "right", mid=950, src_t=0.15, dst_t=0.3),
    ]
    return Diagram("singleton", "Singleton - one Configuration and one EventBus per process "
                   "(nonprofit.patterns.singleton, .observer)", boxes, rels, 1430, 590)


def mvc():
    boxes = [
        Box("Browser", "Admin user (browser)", 30, 90, kind="note", attrs=[
            "http://127.0.0.1:8080", "sends forms + links,", "receives HTML pages"]),
        Box("Server", "JDK HttpServer", 30, 300, kind="note", attrs=["com.sun.net.httpserver", "(App.start)"]),
        Box("Controllers", "Controller  nonprofit.controller", 330, 70, kind="package", attrs=[
            "FrontController (HttpHandler)", "Router, Request, Response", "DashboardController",
            "CrudController (generic CRUD)", "DonationController", "EventController",
            "VolunteerController", "BeneficiaryController", "CommunicationController",
            "LookupController (admin look-ups)"]),
        Box("Views", "View  nonprofit.view", 330, 440, kind="package", attrs=[
            "Layout, PrintLayout, Html", "DashboardView, CrudViews", "DonationViews (receipt...)",
            "EventView, VolunteerView", "BeneficiaryViews", "CommunicationView, LookupViews",
            "ErrorView", "web/admin.css"]),
        Box("Services", "Model - services  nonprofit.model.service", 810, 70, kind="package", attrs=[
            "DonationService", "EventService", "VolunteerService", "BeneficiaryService",
            "CommunicationService", "LookupService", "RecordService", "DashboardService",
            "Outbox, MessageTemplates"]),
        Box("Models", "Model - data  nonprofit.model", 810, 440, kind="package", attrs=[
            "entities: Donor, Donation, Event, ...", "repository: Repository, DataStore,",
            "            LookupTable", "spec: EntitySpec, FieldSpec (form metadata)", "Recipient"]),
        Box("Patterns", "Patterns  nonprofit.patterns", 1290, 70, kind="package", attrs=[
            "strategy.communication / .tax / .matching", "observer", "decorator",
            "factory.donation / .channel", "singleton"]),
        Box("App", "nonprofit.App", 1290, 300, kind="note", attrs=[
            "composition root:", "builds and wires", "everything once"]),
        Box("DB", "data/nonprofit.dat", 1290, 470, kind="note", attrs=["serialized repositories,",
                                                                       "saved after every change"]),
    ]
    rels = [
        Rel("Browser", "Server", "assoc", "HTTP", "", "", "bottom", "top"),
        Rel("Server", "Controllers", "assoc", "handle()", "", "", "right", "left"),
        Rel("Controllers", "Views", "depends", "render(...)", "", "", "bottom", "top"),
        Rel("Views", "Browser", "assoc", "", "", "", "left", "left", mid=12),
        Rel("Controllers", "Services", "assoc", "calls"),
        Rel("Services", "Models", "assoc", "repositories", "", "", "bottom", "top"),
        Rel("Services", "Patterns", "depends", "uses"),
        Rel("Models", "DB", "assoc", "save / load"),
        Rel("Controllers", "Models", "depends", "reads entities", "", "", "right", "left"),
    ]
    return Diagram("mvc-packages", "MVC - packages and the request flow", boxes, rels, 1690, 700)


DIAGRAMS = [domain, strategy_communication, strategy_tax, strategy_matching, observer, decorator,
            factory, singleton, mvc]


def render_png(svg_paths):
    from playwright.sync_api import sync_playwright
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(channel="chrome", headless=True)
        for svg_path, (width, height) in svg_paths:
            page = browser.new_page(viewport={"width": width, "height": height}, device_scale_factor=1.5)
            page.goto(svg_path.as_uri())
            page.screenshot(path=str(svg_path.with_suffix(".png")))
            page.close()
        browser.close()


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    only = set(sys.argv[1:])
    rendered = []
    for build in DIAGRAMS:
        diagram = build()
        if only and diagram.name not in only:
            continue
        (OUT / f"{diagram.name}.puml").write_text(diagram.puml(), encoding="utf-8")
        svg = OUT / f"{diagram.name}.svg"
        svg.write_text(diagram.svg(), encoding="utf-8")
        rendered.append((svg, (diagram.width, diagram.height)))
        print("wrote", diagram.name)
    render_png(rendered)


if __name__ == "__main__":
    main()
