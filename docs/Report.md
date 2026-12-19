# Non-Profit Management System — Project Report

**Course:** CSE336 Software Design Patterns  
**Team:** 23P0279 Ibrahim Ahmed Mohamed Aly; 23P0314 Omar Ahmed Shabaan; 23P0286 Marwan Haitham  
**System:** admin web application for the fictitious *Nour Community Foundation* (Cairo):
donors and donations, volunteers, events, beneficiaries and messages.

The system is written in plain Java 17 with no framework. It uses the JDK's built-in HTTP server,
and the data is kept in one file. It uses twelve design patterns. Each pattern has its own package
under `nonprofit.patterns`, so every pattern is easy to find. Inside each pattern package,
`interfaces` holds the interfaces and abstract classes, and `classes` holds the concrete classes. All 102 JUnit tests pass
(`test.cmd`).

| # | Pattern | Package | Test class |
|:-:|---|---|---|
| 2 | MVC | `nonprofit.controller`, `nonprofit.view`, `nonprofit.model` | `MvcSmokeTest` |
| 3 | Singleton | `nonprofit.patterns.singleton` | `SingletonTest` |
| 4 | Factory | `nonprofit.patterns.factory` | `FactoryTest` |
| 5 | Strategy | `nonprofit.patterns.strategy` | `StrategyTest` |
| 6 | Observer | `nonprofit.patterns.observer` | `ObserverTest` |
| 7 | Decorator | `nonprofit.patterns.decorator` | `DecoratorTest` |
| 8 | State | `nonprofit.patterns.state` | `StateTest` |
| 9 | Template Method | `nonprofit.patterns.template` | `TemplateMethodTest` |
| 10 | Adapter | `nonprofit.patterns.adapter` | `AdapterTest` |
| 11 | Command | `nonprofit.patterns.command` | `CommandTest` |
| 12 | Façade | `nonprofit.patterns.facade` | `FacadeTest` |
| 13 | Proxy | `nonprofit.patterns.proxy` | `ProxyTest` |

Sections 14 to 16 cover the admin pages, the core modules, and how to run and test the system.

## 1. Class diagram

The whole project has one class diagram. Each frame is one package, so each pattern is one frame.
Only the main classes are shown, with one to three key methods each.

Notation (Head First, as in the course labs):

- `+` public, `-` private, `#` protected.
- Solid line with an open arrow: association. Hollow diamond: aggregation.
- Dashed line with an open arrow: dependency.
- Hollow triangle: inheritance (solid line) or implementing an interface (dashed line).
- Every hierarchy has an interface or abstract class at the top and at least two subclasses.
- No class prints to the console except the launcher `nonprofit.Main`.

A request goes through these classes in order:

1. `FrontController` checks that the user is signed in.
2. `Router` picks the controller method for the URL.
3. The controller calls the `NonProfitFacade`. What it gets is a `SecuredFacadeProxy` around the one
   `NonProfitFacadeImpl`.
4. The façade calls the services and the commands. They use the other pattern classes.
5. The controller passes the result to a view, which returns the HTML.

The diagram is on the next page. It is drawn by `tools/class_diagram.py`, and the `.puml`, `.svg`
and `.png` files are in `docs/diagrams/`.

![Class diagram of the whole project](diagrams/class-diagram.png)

## 2. MVC: the web application

**Problem.** Pages, rules and data must not be mixed. A change to a page must not touch the
rules, and the rules must be testable without a browser.

**Solution.** Three layers, each in its own package.

| Role | Classes |
|---|---|
| Model | `nonprofit.model` (records such as `Donor`, `Event`), `model.service` (rules), `model.repository.DataStore` (saves to `data/nonprofit.dat`) |
| View | `nonprofit.view`: `DonationViews`, `EventView`, `Layout`, … Static methods that return HTML. |
| Controller | `FrontController` (one entry for every request), `Router` (URL → method), one controller per area, such as `DonationController` |

**Where to see it.** `MvcSmokeTest` checks the layer rules by reading the source files:

- The model never imports a view or a controller.
- Views never change data.
- Controllers contain no HTML.
- Controllers talk only to the façade.

It also starts the real server and opens the main pages. Tests: `MvcSmokeTest` (12).

## 3. Singleton: one set of settings

**Problem.** The foundation has exactly one set of settings: its name, currency, receipt prefix,
payment gateway and which class each factory builds. Every part of the system must read the same
values, also while the server handles requests on several threads.

**Solution.** `Configuration` has a private constructor and one shared instance. The instance is
created lazily with double-checked locking on a `volatile` field. It reads
`config/settings.properties`.

| Role | Class |
|---|---|
| Singleton | `Configuration` (`getInstance()`, `get(key)`, `set(key, value)`, `currency()`) |
| Also a Singleton | `EventBus` (the one Observer subject, see section 6) |
| Clients | the factories, `DonationService`, the decorators, `DocumentTemplate`, the views |

**Where to see it.** Every page shows the organisation name from the settings. Admin › System
switches the payment gateway, which changes the setting for the whole system. Tests:
`SingletonTest` (5).

## 4. Factory: donation methods and message channels

**Problem.** A gift can be paid by card, cash, cheque, goods or a pledge, and each is processed
differently. Messages go out by e-mail, SMS or WhatsApp. The services should not contain a
`switch` on these codes.

**Solution.** Two factories build the right object from a code. The code-to-class mapping is in
the settings file (the `factory.donation` and `factory.channel` keys), so the factories read it from the
Singleton.

| Role | Donation methods | Channels |
|---|---|---|
| Creator | `DonationMethodFactory` (`create(processor)`) | `ChannelFactory` (`create(code)`) |
| Product | `DonationMethod` (abstract, `process(donation)`) | `Channel` (abstract, `send(address, subject, body)`) |
| Concrete products | `OnlineDonationMethod`, `OfflineDonationMethod`, `ChequeDonationMethod`, `InKindDonationMethod`, `PledgeDonationMethod` | `EmailChannel`, `SmsChannel`, `WhatsAppChannel` |
| Client | `DonationService` | `CommunicationService` |

**Where to see it.** Donations › Record a donation: the payment method decides the status
(*Received* or *Pledged*). Each payment method's processor is set in Admin › Look-up tables ›
Payment methods. Tests: `FactoryTest` (9).

## 5. Strategy: tax rules, volunteer matching and audiences

**Problem.** Some jobs have several ways of doing them, chosen at run time:

- the tax-deductible part of a gift depends on the donation type;
- a coordinator picks volunteers by skills, by free days, or by a balance of both;
- donors, volunteers, beneficiaries and attendees are each contacted differently.

**Solution.** Each family is one interface with one class per algorithm. The context holds the
interface and does not know which class it has.

| Role | Tax | Matching | Communication |
|---|---|---|---|
| Strategy | `TaxDeductionStrategy` | `MatchingStrategy` | `CommunicationStrategy` |
| Concrete strategies | `FullDeductionStrategy`, `BenefitAdjustedStrategy`, `InKindAppraisalStrategy` | `SkillMatchStrategy`, `AvailabilityMatchStrategy`, `BalancedMatchStrategy` | `DonorCommunicationStrategy`, `VolunteerCommunicationStrategy`, `BeneficiaryCommunicationStrategy`, `AttendeeCommunicationStrategy` |
| Context | `DonationService` (`forRule(...)` from the donation type) | `VolunteerMatcher` (`setStrategy`) | `CommunicationService` (by recipient kind) |

**Where to see it.**

- A donor's tax statement shows the deductible amount for each gift.
- On an event page, the *Matching strategy* drop-down changes the suggested volunteers.
- Messages: donors get branded e-mail, and urgent volunteer news goes by SMS or WhatsApp.

Tests: `StrategyTest` (8).

## 6. Observer: reactions to what happens

**Problem.** When a donation is received, the donor must be thanked, the audit log must be written,
and the dashboard counters must change. `DonationService` should not have to know about all of
these, and adding a new reaction should not change the service.

**Solution.** Services publish small event records on the `EventBus`. Observers subscribe to the
event types they care about. `ObserverWiring` is the only place that subscribes them.

| Role | Class |
|---|---|
| Subject | `EventBus` (`subscribe`, `unsubscribe`, `publish`) |
| Observer | `Observer` (`update(event)`) |
| Concrete observers | `AuditLogObserver`, `DashboardCounters`, and the notifiers in `Notifiers` (thank-you, ticket confirmation, event change, volunteer assignment, distribution) |
| Events | the records in `Events`, such as `DonationReceived` and `AttendeeRegistered` |
| Publishers | `DonationService`, `EventService`, `VolunteerService`, `BeneficiaryService`, … |

If one observer fails, the bus still calls the others.

**Where to see it.** Record a received
donation: the thank-you message appears under Messages, the audit log gets a line, and the dashboard
counters go up. Tests: `ObserverTest` (6).

## 7. Decorator: adding parts to a message

**Problem.** The same message text needs different extras for different audiences: a branded
header, a signature, an unsubscribe line. Writing one class for every combination would not scale.

**Solution.** Every extra is a decorator that wraps a `Message` and adds its part when the message
is rendered. Decorators can be stacked in any order.

| Role | Class |
|---|---|
| Component | `Message` (`render()`) |
| Concrete component | `TextMessage` |
| Decorator | `MessageDecorator` (abstract, holds the wrapped `Message`) |
| Concrete decorators | `BrandingDecorator`, `SignatureDecorator`, `UnsubscribeFooterDecorator` |
| Client | the communication strategies (section 5) choose the decorators |

For example, a donor e-mail is
`new UnsubscribeFooterDecorator(new SignatureDecorator(new BrandingDecorator(message), "Donor Relations Team"))`.
A beneficiary SMS is not decorated.

**Where to see it.** The Messages page (Message log) shows the branding, signature and footer on donor
e-mails. Tests: `DecoratorTest` (4).

## 8. State: the event lifecycle

**Problem.** An event is *Planned*, *Open*, *Completed* or *Cancelled*. What may happen depends on
that status. Registration is allowed only while the event is open. A completed event cannot be
reopened. Without the pattern these rules become `if (status == ...)` checks everywhere.

**Solution.** Each status is a state class. `Event` passes every lifecycle request to its current
state object, which either makes the move or refuses it with a `DomainException`.

| Role | Class |
|---|---|
| Context | `model.Event` (`state()`, `changeState(next)`, `open()`, `postpone()`, `complete()`, `cancel()`) |
| State | `EventState` (interface) |
| Concrete states | `PlannedState`, `OpenState`, `CompletedState`, `CancelledState` (one shared object each, in `EventStates`) |
| Client | `EventService` |

| State | Moves | Register | Check in | Assign volunteers | Log hours |
|---|---|:-:|:-:|:-:|:-:|
| Planned | open → Open, cancel → Cancelled | | | ✓ | |
| Open | complete → Completed, postpone → Planned, cancel → Cancelled | ✓ | ✓ | ✓ | ✓ |
| Completed | none (final) | | ✓ | | ✓ |
| Cancelled | postpone → Planned (reinstate) | | | | |

**Where to see it.** An event page shows only the buttons that the current state allows. Tests:
`StateTest` (11).

## 9. Template Method: printable documents

**Problem.** The foundation prints a donation receipt, a tax statement, a volunteer certificate
and an attendance report. All four have the same letterhead, number, recipient, body, totals,
signature and footer, in the same order. Only some of these steps differ.

**Solution.** `DocumentTemplate.generate()` is `final` and fixes the order of the steps. The steps
that differ are abstract methods. Optional steps are hooks with a default.

| Role | Class |
|---|---|
| Abstract class | `DocumentTemplate`: `generate()` (template method); abstract `kind()`, `documentNumber()`, `title()`, `addRecipient`, `addBody`, `addTotals`; hooks `checkIssuable()`, `closingMessage()`, `notes()`, `needsSignature()` |
| Concrete classes | `DonationReceiptDocument`, `TaxStatementDocument`, `VolunteerCertificateDocument`, `AttendanceReportDocument` |
| Client | `DocumentService` |

The certificate uses the `checkIssuable()` hook to refuse a volunteer with no hours. The attendance
report needs no signature.

**Where to see it.** Donation › Receipt, Donor › Tax statement, Volunteer › Certificate, Event ›
Attendance report. Tests: `TemplateMethodTest` (8).

## 10. Adapter: payment gateways

**Problem.** Card gifts are charged through a payment provider, and each provider has its own API.
NilePay takes amounts in piasters and answers with number codes. PyramidCard takes a map of fields
and answers with a text such as `"APPROVED|ref"`. The system should not depend on either API.

**Solution.** Each provider class is wrapped in an adapter that implements the one interface the
system uses. The provider classes are simulations, and their ids and keys are fake.

| Role | Class |
|---|---|
| Target | `PaymentGateway` (`charge(amount, currency, description): PaymentResult`) |
| Adapters | `NilePayAdapter` (pounds → piasters, codes → result), `PyramidCardAdapter` (builds the field map, reads the answer) |
| Adaptees | `NilePaySdk`, `PyramidCardApi` |
| Client | `OnlineDonationMethod` (a Factory product, section 4) |

`PaymentGateways` holds both adapters. The setting `payment.gateway` chooses the current one.

**Where to see it.** Record a donation with the method *Online card*. A declined card is not
recorded. Admin › System switches between NilePay and PyramidCard. Tests: `AdapterTest` (5).

## 11. Command: undo and the action history

**Problem.** Staff make mistakes: a wrong status change, a volunteer assigned to the wrong event, a
deleted donation. The system needs an Undo and a list of what was done. "Mark everyone present"
must also count as one action.

**Solution.** Each action is an object with `execute()` and `undo()`. The invoker runs it, keeps it
in a history and can undo the last one, without knowing what the action does.

| Role | Class |
|---|---|
| Command | `Command` (`execute()`, `undo()`, `description()`) |
| Concrete commands | `ChangeEventStateCommand`, `RegisterAttendeeCommand`, `SetAttendanceCommand`, `AssignVolunteerCommand`, `DeleteDonationCommand` |
| Macro command | `MacroCommand` (runs all steps; if one fails, the finished steps are undone) |
| Invoker | `CommandInvoker` (`run`, `undoLast`, `history`; keeps the last 100 actions) |
| Receivers | `EventService`, `VolunteerService`, `DonationService` |
| Client | `NonProfitFacadeImpl` (creates the commands) |

**Where to see it.**

- After one of these actions, the message at the top of the page has an **Undo** button.
- Event › "Mark everyone present" is a `MacroCommand`, and one Undo reverses all of it.
- Admin › Action history lists every action.

Tests: `CommandTest` (8).

## 12. Façade: one entry point for the controllers

**Problem.** A page often needs several services at once. For example, the event page needs the
event, its registrations, its volunteers, suggested volunteers and look-up names. If the
controllers called all the services, they would know too much and repeat the same work.

**Solution.** `NonProfitFacade` offers one method for each thing a page needs.
`NonProfitFacadeImpl` combines the subsystems behind it. For example, `eventOverview(...)` gathers
everything the event page shows.

| Role | Class |
|---|---|
| Façade | `NonProfitFacade` (interface) and `NonProfitFacadeImpl` |
| Subsystem classes | `DonationService`, `EventService`, `VolunteerService`, `BeneficiaryService`, `CommunicationService`, `DocumentService`, `UserService`, `DataStore`, `CommandInvoker` |
| Clients | the page controllers, through `FacadeSource` |

**Where to see it.** Every controller in `nonprofit.controller` imports only the façade types, and
`MvcSmokeTest` checks this. Tests: `FacadeTest` (6).

## 13. Proxy: role checks in front of the façade

**Problem.** Users have roles. A Viewer must not change data or see beneficiaries' personal data.
Only an Admin may delete records, manage look-up tables and users, or open the admin pages. Writing
these checks in every controller would repeat them and make them easy to forget.

**Solution.** A protection proxy implements the same `NonProfitFacade` interface. It checks the
signed-in user's permission and then passes the call to the real façade. A refused call never
reaches the real façade: the proxy throws `AccessDeniedException`, and the `Router` shows a 403
page or an error message.

| Role | Class |
|---|---|
| Subject | `NonProfitFacade` |
| Real subject | `NonProfitFacadeImpl` |
| Proxy | `SecuredFacadeProxy` (`real`, `user`, `require(permission, what)`) |
| Supporting classes | `User`, `Role`, `Permission`, `SessionManager` (sign-in), `PasswordHasher` |
| Created by | `App`: for each request, `new SecuredFacadeProxy(facade, request.user())` |

| Role | Permissions |
|---|---|
| Admin | all |
| Staff | view, view private data, operate |
| Viewer | view |

Passwords are stored only as salted PBKDF2 hashes. The session cookie is `HttpOnly`.

**Where to see it.** Sign in as `viewer` / `Viewer#2026`. The menu hides Beneficiaries, Messages
and the admin-only pages. Opening `/records/beneficiaries` directly returns 403. Tests:
`ProxyTest` (11).

## 14. Admin pages

| Page | Who | What it does |
|---|---|---|
| Look-up tables `/admin/lookups` | Admin edits, others view | CRUD for the 6 look-up tables (donation types, payment methods, skills, event types, need categories, channels) |
| Action history `/admin/history` | every role (Undo: Staff, Admin) | all commands, newest first, with Undo for the last one |
| Users and roles `/admin/users` | Admin | create accounts, change role, reset password, deactivate. At least one active Admin must remain. |
| Audit log `/admin/audit` | Admin | the trail written by `AuditLogObserver`, newest first |
| System `/admin/system` | Admin | payment-gateway switch, record count per table, live counters, list of the patterns |

Tests: `AdminPagesTest` (3), `LookupCrudTest` (6).

## 15. Core module management

All modules are reached through the façade and the proxy:

- **Donors and donations:** CRUD, payment methods (Factory, Adapter), tax rules (Strategy),
  receipts and tax statements (Template Method), delete with Undo (Command).
- **Volunteers:** CRUD, skills, matching (Strategy), hours, certificates.
- **Events:** CRUD, lifecycle (State), registration, check-in, volunteer assignment (Command).
- **Beneficiaries:** CRUD, distributions, impact by need.
- **Messages:** announcements to an audience (Strategy, Decorator, Factory channels) and automatic
  messages (Observer).
- **Look-up tables and users:** see section 14.

## 16. Running and testing

```bat
run.cmd          rem starts the server on http://127.0.0.1:8080
test.cmd         rem runs all tests: OK (102 tests)
```

Sample accounts: `admin` / `Admin#2026`, `staff` / `Staff#2026`, `viewer` / `Viewer#2026`.

The tests are one test class per pattern (see the table at the top), plus `MvcSmokeTest`,
`LookupCrudTest` and `AdminPagesTest`. `AllTests` runs them all in pattern order.
