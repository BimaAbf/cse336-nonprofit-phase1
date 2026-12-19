# Non-Profit Management System - CSE336 Design Patterns (Phase 1)

**Team:** 23P0279 Ibrahim Ahmed Mohamed Aly; 23P0314 Omar Ahmed Shabaan; 23P0286 Marwan Haitham

A local admin web application for a fictitious non-profit, the **Nour Community Foundation**
(Cairo). It covers donations, volunteers, events, beneficiaries and communication, and is built to
show the Phase 1 design patterns: **Strategy, Observer, Decorator, Factory, Singleton, MVC** and
**CRUD look-up tables**.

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

Email, SMS, WhatsApp and social media are **simulated**: messages are written to `data/outbox.txt`
and listed on the communication page. Nothing leaves the computer, and there are no credentials anywhere.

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
config/settings.properties   organisation details, currency, factory mappings (Singleton reads it)
src/main/java/nonprofit/
  App.java                   composition root + main(): builds and wires everything
  SampleData.java            fictitious sample data
  core/                      Money (BigDecimal), exceptions, text templates
  model/                     MVC Model: entities (Donor, Donation, Event, ...), Recipient
    repository/              Repository, DataStore (file persistence), LookupTable (6 tables)
    spec/                    EntitySpec / FieldSpec: form metadata for the generic CRUD
    service/                 business logic: DonationService, EventService, VolunteerService,
                             BeneficiaryService, CommunicationService, LookupService, ...
  view/                      MVC View: classes that turn data into HTML (Layout, CrudViews, ...)
  controller/                MVC Controller: FrontController, Router, one controller per module
  patterns/
    strategy/communication   CommunicationStrategy + 4 audiences
    strategy/tax             TaxDeductionStrategy + 3 tax rules
    strategy/matching        MatchingStrategy + 3 rules, VolunteerMatcher (context)
    observer/                EventBus (Subject + Singleton), Observer, Events, observers, wiring
    decorator/               Message, TextMessage, MessageDecorator + 5 decorators
    factory/donation         DonationMethodFactory + 5 donation methods
    factory/channel          ChannelFactory + 4 simulated channels
    singleton/               Configuration (thread-safe Singleton)
src/test/java/nonprofit/     JUnit tests, one class per pattern + MVC smoke + look-up CRUD
web/admin.css                stylesheet of the admin pages
lib/junit-3.8.1.jar          test library
docs/
  Client-Requirements.md     requirements (+ .html and .pdf copies)
  Pattern-Map.md             rubric line -> files, classes, test, talking point
  Phase1-Explanation.md      short explanation sheet with demo clicks
  diagrams/                  PlantUML sources (.puml) + rendered .svg and .png
  screenshots/               screenshots of the admin pages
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

## Tests

`test.cmd` runs 51 JUnit tests:

| Test class | Tests | Covers |
|---|---|---|
| `SingletonTest` | 5 | one instance, shared state, private constructors, 40-thread race |
| `ObserverTest` | 6 | subscribe/unsubscribe, base-type subscription, failing observer, donation -> audit + counters + thank-you, pledges, event change -> attendees |
| `StrategyTest` | 8 | tax rules, rule chosen from look-up, swapping matching strategies, consent-based channels, urgent channel |
| `DecoratorTest` | 6 | stacking order, nesting, Arabic full/partial, different stacks per audience |
| `FactoryTest` | 9 | products per key, configuration-driven re-mapping, validation per product, unknown keys, outbox, inactive channel |
| `MvcSmokeTest` | 11 | layer rules, **real server: 204 admin pages return HTTP 200**, 404s, CRUD flows, data survives restart |
| `LookupCrudTest` | 6 | create/edit/deactivate/delete in all 6 tables, validation, in-use protection, audit |

## Regenerating the docs (optional, needs Python + Playwright + Chrome)

```bat
python tools\diagrams.py          rem class diagrams -> docs\diagrams (.puml, .svg, .png)
python tools\build_docs.py        rem Client-Requirements.html and .pdf
python tools\screenshots.py       rem screenshots of a running server (start run.cmd first)
```

PlantUML is not installed here, so `tools/diagrams.py` draws the SVG itself from the same
description that produces the `.puml` files; the `.puml` files can be opened in any PlantUML
viewer if you want PlantUML's own layout.

## What you still need to do

1. Collect real requirements (see the honesty note above) and replace the `ASSUMED` answers.
2. Put your name, student ID and section on the diagrams/report if your instructor requires it.
3. Rehearse the 5-minute demo using `docs/Phase1-Explanation.md` (each section ends with what to click).
