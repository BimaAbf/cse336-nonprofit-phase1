# Non-Profit Management System - CSE336 Design Patterns

**Team:** 23P0279 Ibrahim Ahmed Mohamed Aly; 23P0314 Omar Ahmed Shabaan; 23P0286 Marwan Haitham

A local admin web application for a fictitious non-profit, the **Nour Community Foundation**
(Cairo). It covers donors and donations, volunteers, events, beneficiaries and messages.

It uses twelve design patterns, and each one has its own package under
`src/main/java/nonprofit/patterns/`. Inside each pattern package, `interfaces/` holds the
interfaces and abstract classes and `classes/` holds the concrete classes:

| Pattern | Package | Used for |
|---|---|---|
| **MVC** | `controller`, `view`, `model` | the web application |
| **Singleton** | `patterns/singleton` | one set of settings (`Configuration`) |
| **Factory** | `patterns/factory` | donation methods and message channels |
| **Strategy** | `patterns/strategy` | tax rules, volunteer matching, how each audience is contacted |
| **Observer** | `patterns/observer` | audit log, dashboard counters, automatic messages |
| **Decorator** | `patterns/decorator` | branding, signature and unsubscribe line on messages |
| **State** | `patterns/state` | the event lifecycle (Planned, Open, Completed, Cancelled) |
| **Template Method** | `patterns/template` | printable documents (receipt, tax statement, certificate, attendance) |
| **Adapter** | `patterns/adapter` | two payment gateways behind one interface |
| **Command** | `patterns/command` | undoable actions and the action history |
| **Façade** | `patterns/facade` | one entry point for the controllers |
| **Proxy** | `patterns/proxy` | role checks in front of the façade |

The report, with one section per pattern and one class diagram of the whole project, is
[docs/Project-Report.pdf](docs/Project-Report.pdf) (Word file:
[docs/Project-Report.docx](docs/Project-Report.docx); plain-text version: [docs/Report.md](docs/Report.md)).

## Stack

| Choice | Reason |
|---|---|
| **Java 17+** (compiled with `--release 17`) | The course language for GoF patterns and class diagrams. |
| **No build tool**: plain `javac` through `build.cmd` | The JDK alone is enough. |
| **Web: the JDK's `com.sun.net.httpserver.HttpServer`** | Built into the JDK; no framework needed for server-rendered pages. |
| **Data: in-memory tables saved to `data/nonprofit.dat`** | Every change is written to disk at once, so data survives restarts. |
| **Tests: JUnit 3.8.1** (`lib/junit-3.8.1.jar`) | Runs with `junit.textui.TestRunner`, no extra tools. |
| Money: `BigDecimal`, 2 decimals, EGP | Exact amounts, no rounding errors. |

E-mail, SMS, WhatsApp and card payments are **simulated**. Messages are written to
`data/outbox.txt` and listed on the Messages page. The payment "vendor" classes only imitate a
payment SDK. Nothing leaves the computer, and the ids and keys in `config/settings.properties`
are fake.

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
then the usual install folders, then `javac` on `PATH`). The server only listens on `127.0.0.1`.

### Signing in

Every page needs a signed-in account. When the data file has no accounts, these three sample
accounts are created (local demo only; change the passwords on **Admin > Users and roles**):

| Username | Password | Role | May do |
|---|---|---|---|
| `admin` | `Admin#2026` | Admin | Everything, including deletes, look-up tables and user accounts |
| `staff` | `Staff#2026` | Staff | Day-to-day work: record, register, assign, check in, send, undo |
| `viewer` | `Viewer#2026` | Viewer | Read only, without beneficiaries' personal data or the messages |

Passwords are stored only as salted PBKDF2 hashes. A session ends on sign-out or when the server
restarts.

## Folder tour

```
config/settings.properties   organisation details, currency, factory mappings, payment gateway
src/main/java/nonprofit/
  Main.java                  launcher: starts the server (the only class that prints)
  App.java                   builds and connects all the objects
  SampleData.java            fictitious sample data
  core/                      Money (BigDecimal), exceptions, text templates
  model/                     MVC Model: Donor, Donation, Event, User, Role, Permission, ...
    repository/              Repository, DataStore (file storage), LookupTable (6 tables)
    spec/                    form descriptions for the generic CRUD pages
    service/                 rules: DonationService, EventService, VolunteerService,
                             BeneficiaryService, CommunicationService, DocumentService,
                             UserService, SessionManager, PasswordHasher, ...
  view/                      MVC View: classes that turn data into HTML
  controller/                MVC Controller: FrontController, Router, one controller per area
  patterns/                  one folder per pattern; inside it, interfaces/ holds the
                             interfaces and abstract classes, classes/ the concrete classes
    singleton/classes        Configuration
    factory/interfaces       DonationMethod, Channel (abstract products)
    factory/classes          DonationMethodFactory + 5 donation methods,
                             ChannelFactory + Email/Sms/WhatsApp channels
    strategy/interfaces      TaxDeductionStrategy, MatchingStrategy, CommunicationStrategy
    strategy/classes         3 tax rules, 3 matching rules + VolunteerMatcher, 4 audiences
    observer/interfaces      Observer, DomainEvent
    observer/classes         EventBus, Events, AuditLogObserver, DashboardCounters, notifiers,
                             ObserverWiring
    decorator/interfaces     Message, MessageDecorator (abstract)
    decorator/classes        TextMessage, Branding/Signature/UnsubscribeFooter decorators
    state/interfaces         EventState
    state/classes            Planned/Open/Completed/CancelledState, EventStates
    template/interfaces      DocumentTemplate (abstract, holds the template method)
    template/classes         4 documents, PrintedDocument
    adapter/interfaces       PaymentGateway
    adapter/classes          NilePay and PyramidCard adapters + simulated SDKs, PaymentGateways
    command/interfaces       Command
    command/classes          5 commands, MacroCommand, CommandInvoker
    facade/interfaces        NonProfitFacade
    facade/classes           NonProfitFacadeImpl
    proxy/classes            SecuredFacadeProxy
src/test/java/nonprofit/     JUnit tests: one class per pattern + MVC smoke + look-up CRUD + admin
web/admin.css                stylesheet of the admin pages
lib/junit-3.8.1.jar          test library
docs/
  Project-Report.pdf, .docx  the report: each pattern, roles -> classes, where to see it
  Report.md                  plain-text version of the report
  diagrams/                  the class diagram (.puml + .svg + .png)
tools/                       optional Python helpers for the docs only (not part of the app)
data/                        created at run time: nonprofit.dat, outbox.txt
```

## Pages

- **Dashboard:** key figures and live counters.
- **Donors and donations:** CRUD, record a gift with any payment method, receipts, tax statements.
- **Volunteers:** CRUD with skills and availability, hours, certificates.
- **Events:** CRUD, state buttons, registration, check-in, volunteer matching, "Mark everyone
  present", attendance report.
- **Beneficiaries:** CRUD, distributions. **Impact:** totals per need category.
- **Messages:** send to a group, message log, outbox.
- **Admin:** look-up tables, action history with Undo, users and roles, audit log, system page
  (payment-gateway switch, record counts, live counters, list of the patterns).

A Viewer does not see the menu entries they may not open, and a forbidden page returns 403.

## Tests

`test.cmd` runs 102 JUnit tests (`AllTests`, in pattern order):

| Test class | Tests | Covers |
|---|---|---|
| `StrategyTest` | 8 | tax rules, rule chosen from the look-up table, swapping matching strategies, channels per audience |
| `ObserverTest` | 6 | subscribe/unsubscribe, a failing observer, donation -> audit + counters + thank-you |
| `DecoratorTest` | 4 | plain message, stacking order, wrapping a decorator, different stacks per audience |
| `FactoryTest` | 9 | products per key, mapping from the settings, validation per product, unknown keys |
| `SingletonTest` | 5 | one instance, shared state, private constructor, many threads at once |
| `StateTest` | 11 | delegation to the state, allowed and refused moves, what each state permits |
| `TemplateMethodTest` | 8 | final template method, fixed step order, hooks, the 4 documents |
| `AdapterTest` | 5 | one interface for both gateways, pounds -> piasters, switching gateway, declined card |
| `CommandTest` | 8 | execute/undo, failed command not kept, undo one at a time, macro and rollback, Undo button |
| `FacadeTest` | 6 | one interface + one implementation, one call uses several subsystems, validation |
| `ProxyTest` | 11 | same interface as the real façade, refused calls never reach it, each role, sign-in |
| `MvcSmokeTest` | 12 | layer rules, the real server's main pages return HTTP 200, 404s, CRUD flows |
| `LookupCrudTest` | 6 | create/edit/deactivate/delete in all 6 tables, validation, in-use protection |
| `AdminPagesTest` | 3 | audit log newest first, gateway switch, admin-only pages |

## Regenerating the class diagram (optional, needs Python + Chrome)

```bat
cd tools
python class_diagram.py           rem the class diagram -> docs\diagrams
```

PlantUML is not installed here, so `tools/uml.py` draws the SVG itself from the same description
that produces the `.puml` file, and headless Chrome turns it into a PNG.
