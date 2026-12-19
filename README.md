# Non-Profit Management System - CSE336 Design Patterns (Phase 2)

**Team:** 23P0279 Ibrahim Ahmed Mohamed Aly; 23P0314 Omar Ahmed Shabaan; 23P0286 Marwan Haitham

A local admin web application for a fictitious non-profit, the **Nour Community Foundation**
(Cairo). It covers donations, volunteers, events, beneficiaries and communication.

| Phase | Patterns |
|---|---|
| 1 | **Strategy, Observer, Decorator, Factory, Singleton, MVC**, CRUD look-up tables |
| 2 | **State** (event lifecycle), **Template Method** (printable documents), **Adapter** (payment gateways, Facebook/X), **Command** (undoable actions + history), **Façade** (one entry point for the controllers), **Proxy** (role checks), sign-in with roles, admin pages |

The Phase 2 explanation, with one class diagram per pattern, is in
[docs/phase2/Phase2-Report.md](docs/phase2/Phase2-Report.md).

> **Requirements honesty note.** `docs/Client-Requirements.md` contains an interview guide and
> answers marked **ASSUMED**. They were not collected from real people. The rubric awards marks
> for requirements *collected from users*, so you must interview real stakeholders, replace every
> `ASSUMED` block with what they said, and update the extended requirements to match.

## Stack and why

| Choice | Reason |
|---|---|
| **Java 17+** (tested with JDK 24, compiled with `--release 17`) | The course language for GoF patterns and class diagrams. |
| **No build tool**: plain `javac` through `build.cmd` | Maven and Gradle are not installed; the JDK alone is enough. |
| **Web layer: JDK `com.sun.net.httpserver.HttpServer`** | Built into the JDK; no framework needed for server-rendered HTML pages. |
| **Persistence: in-memory repositories saved to `data/nonprofit.dat`** | No JDBC driver (SQLite/H2) is available offline. Every change is written to disk at once, so CRUD data survives restarts. |
| **Tests: JUnit 3.8.1** (`lib/junit-3.8.1.jar`, copied from the local Maven cache) | The only JUnit version on this machine with a runnable launcher (`junit.textui.TestRunner`). |
| Money: `BigDecimal`, 2 decimals, EGP | Exact amounts, no floating-point rounding. |

Email, SMS, WhatsApp, social media and card payments are **simulated**: messages are written to
`data/outbox.txt` and listed on the communication page, and the "vendor" classes in
`nonprofit.vendor` only imitate a payment SDK and the Facebook/X clients. Nothing leaves the
computer; the ids and tokens in `config/settings.properties` are fake.

## Run it (Windows)

Open a terminal in this folder (`CSE336-NonProfit`) and run:

```bat
run.cmd
```

Then open **http://127.0.0.1:8080**. The first start loads the fictitious sample data. Stop the
server with `Ctrl+C`.

| Command | What it does |
|---|---|
| `build.cmd` | compiles `src\main\java` into `out\classes` |
| `run.cmd` | builds, then starts the server on port 8080 (keeps existing data) |
| `run.cmd --reset` | deletes `data\nonprofit.dat` and `data\outbox.txt`, reloads the sample data |
| `run.cmd 9090` | uses another port |
| `test.cmd` | builds, compiles the tests and runs all JUnit tests |

The same without the scripts:

```bat
javac -encoding UTF-8 --release 17 -sourcepath src\main\java -d out\classes src\main\java\nonprofit\Main.java
java -cp out\classes nonprofit.Main

javac -encoding UTF-8 --release 17 -cp out\classes;lib\junit-3.8.1.jar -sourcepath src\test\java -d out\test-classes src\test\java\nonprofit\AllTests.java
java -cp out\classes;out\test-classes;lib\junit-3.8.1.jar junit.textui.TestRunner nonprofit.AllTests
```

Run the commands from this folder: the program reads `config\settings.properties` and
`web\admin.css` relative to it. The scripts find a JDK by themselves (`find-jdk.cmd`: `JAVA_HOME`,
then the usual install folders, then `javac` on `PATH`). The server only listens on `127.0.0.1`
(this computer) and is meant for local demonstration.

### Signing in (Phase 2)

Every page needs a signed-in account. When the data file has no accounts, these three sample
accounts are created (local demo only; change the passwords on **Admin > Users and roles**):

| Username | Password | Role | May do |
|---|---|---|---|
| `admin` | `Admin#2026` | Admin | Everything, including deletes, look-up tables and user accounts |
| `staff` | `Staff#2026` | Staff | Day-to-day work: record, register, assign, check in, send, undo |
| `viewer` | `Viewer#2026` | Viewer | Read only, without beneficiaries' personal data or the message log |

Passwords are stored only as salted PBKDF2 hashes. Five wrong passwords lock a username for five
minutes; a session ends after eight idle hours or when the server restarts.


## Folder tour

```
config/settings.properties   organisation details, currency, factory mappings, payment gateway,
                             fake social/payment ids (Singleton reads it)
src/main/java/nonprofit/
  Main.java                  launcher: starts the server (the only class that prints)
  App.java                   composition root: builds and wires everything
  SampleData.java            fictitious sample data
  core/                      Money (BigDecimal), exceptions (incl. AccessDeniedException), templates
  model/                     MVC Model: entities (Donor, Donation, Event, User, Role, Permission, ...)
    repository/              Repository, DataStore (file persistence), LookupTable (6 tables)
    spec/                    EntitySpec / FieldSpec: form metadata for the generic CRUD
    service/                 business logic: DonationService, EventService, VolunteerService,
                             BeneficiaryService, CommunicationService, DocumentService,
                             UserService, LookupService, ...
  facade/                    NonProfitFacade (Facade interface) + NonProfitFacadeImpl
  security/                  PasswordHasher (PBKDF2), SessionManager (cookies, lockout)
  vendor/                    simulated third-party code the Adapters wrap
    payment/                 NilePaySdk, PyramidCardApi
    social/                  FacebookGraphClient, XApiClient
  view/                      MVC View: classes that turn data into HTML (Layout, CrudViews, ...)
  controller/                MVC Controller: FrontController, Router, one controller per module;
                             controllers only see the facade (FacadeSource)
  patterns/
    strategy/communication   CommunicationStrategy + 4 audiences
    strategy/tax             TaxDeductionStrategy + 3 tax rules
    strategy/matching        MatchingStrategy + 3 rules, VolunteerMatcher (context)
    observer/                EventBus (Subject + Singleton), Observer, Events, observers, wiring
    decorator/               Message, TextMessage, MessageDecorator + 5 decorators
    factory/donation         DonationMethodFactory + 5 donation methods
    factory/channel          ChannelFactory + channels (incl. the social adapters)
    singleton/               Configuration (thread-safe Singleton)
    state/                   EventState + Planned/Open/Completed/Cancelled, EventStates
    template/                DocumentTemplate + receipt, tax statement, certificate, attendance
    adapter/payment          PaymentGateway (Target), NilePayAdapter, PyramidCardAdapter
    adapter/social           FacebookPageAdapter, XPostAdapter (Target: Channel)
    command/                 Command, 9 concrete commands, MacroCommand, CommandInvoker
    proxy/                   SecuredFacadeProxy (protection proxy)
src/test/java/nonprofit/     JUnit tests, one class per pattern + MVC smoke + look-up CRUD + admin
web/admin.css                stylesheet of the admin pages
lib/junit-3.8.1.jar          test library
docs/
  phase2/Phase2-Report.md    Phase 2 explanation: each pattern, roles -> classes, where to see it
  phase2/diagrams/           Phase 2 class diagrams (.puml + rendered .svg and .png)
  Client-Requirements.md     Phase 1 requirements (+ .html and .pdf copies)
  Pattern-Map.md             Phase 1 rubric line -> files, classes, test
  Phase1-Explanation.md      Phase 1 explanation sheet
  diagrams/                  Phase 1 class diagrams
tools/                       optional Python helpers for the docs only (not part of the app)
data/                        created at run time: nonprofit.dat, outbox.txt
```

## Admin pages

Dashboard (key figures, live Observer counters, audit log) - Donors (CRUD, donor page with
deductible amounts, annual tax statement) - Donations (record with any payment method, mark
pledges received, printable receipts) - Volunteers (CRUD with skills and availability, total hours)
- Events (CRUD, registration with ticket codes, check-in, volunteer matching, hours) -
Beneficiaries (CRUD, distributions) - Impact (per need category) - Messages & social (send to a
group, post to Facebook/X, message log, outbox) - Look-up tables (CRUD for donation types, payment
methods, skills, event types, need categories, communication channels).

Phase 2 adds, under **Admin** (Admin role only unless noted):

| Page | What it does |
|---|---|
| Action history (`/admin/history`, every role) | every command run, newest first; Staff and Admin can **Undo** the last undoable action |
| Users and roles (`/admin/users`) | create accounts, change role, reset password, deactivate (at least one active admin is kept) |
| Audit log (`/admin/audit`) | filter by action and search the text |
| System (`/admin/system`) | record counts per table, settings (secrets hidden), observer failures, **switch the payment gateway** (NilePay / PyramidCard), table of the design patterns in the system |

Lists of donors, volunteers, events, beneficiaries and donations have a search box; donations can
also be filtered by status. Event pages show only the state buttons the current state allows
(State), print documents (Template Method), and offer "Send reminder" / "Mark everyone present"
(Command). Viewers do not see menu entries they may not open, and a forbidden page returns 403
(Proxy).

## Tests

`test.cmd` runs 116 JUnit tests:

| Test class | Tests | Covers |
|---|---|---|
| `SingletonTest` | 5 | one instance, shared state, private constructors, 40-thread race |
| `ObserverTest` | 6 | subscribe/unsubscribe, base-type subscription, failing observer, donation -> audit + counters + thank-you, pledges, event change -> attendees |
| `StrategyTest` | 8 | tax rules, rule chosen from look-up, swapping matching strategies, consent-based channels, urgent channel |
| `DecoratorTest` | 6 | stacking order, nesting, Arabic full/partial, different stacks per audience |
| `FactoryTest` | 9 | products per key, configuration-driven re-mapping, validation per product, unknown keys, outbox, inactive channel |
| `StateTest` | 11 | delegation to the state object, allowed/refused transitions, reinstating, what each state permits, undo restore, buttons per state |
| `TemplateMethodTest` | 8 | final template method, fixed step order, hooks, each of the 4 documents, refused certificate, printed pages |
| `AdapterTest` | 9 | one Target for both gateways, pounds -> piasters, switching gateway at run time, declined card not recorded, Facebook/X adapters, X length limit, vendor errors |
| `CommandTest` | 11 | execute/undo of the commands, failed commands not kept, macro check-in and rollback, non-undoable reminders skipped, stale undo reported, Undo button |
| `FacadeTest` | 6 | one interface + one implementation, one call combines several subsystems, actions go through the invoker, validation |
| `ProxyTest` | 12 | same interface as the real facade, refused calls never reach it, each role, salted hashes, sign-in cookie, lockout, account management, sign-out |
| `AdminPagesTest` | 7 | search and donation filters, audit filters, system page without secrets, gateway switch, observer failures, admin-only pages |
| `MvcSmokeTest` | 12 | layer rules (controllers see only the facade), **real server: 222 admin pages return HTTP 200**, 404s, CRUD flows, data survives restart |
| `LookupCrudTest` | 6 | create/edit/deactivate/delete in all 6 tables, validation, in-use protection, audit |

## Regenerating the docs (optional, needs Python + Chrome)

```bat
cd tools
python diagrams_phase2.py         rem Phase 2 class diagrams -> docs\phase2\diagrams
python diagrams.py                rem Phase 1 class diagrams -> docs\diagrams
```

PlantUML is not installed here, so the scripts draw the SVG themselves from the same description
that produces the `.puml` files (`tools/uml.py`), and headless Chrome turns each SVG into a PNG.
The `.puml` files can be opened in any PlantUML viewer if you want PlantUML's own layout.
