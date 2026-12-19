# Non-Profit Management System — Phase 2 Report

**Course:** CSE336 Software Design Patterns  
**Team:** 23P0279 Ibrahim Ahmed Mohamed Aly; 23P0314 Omar Ahmed Shabaan; 23P0286 Marwan Haitham  
**System:** admin web application for the fictitious *Nour Community Foundation* (Cairo):
donations, volunteers, events, beneficiaries and communication.

Phase 2 adds six patterns to the Phase 1 system (Strategy, Observer, Decorator, Factory,
Singleton, MVC). It also adds sign-in with roles and four admin pages. All 116 JUnit tests pass
(`test.cmd`). The smoke test starts the real server and opens 222 admin pages, and every one
returns HTTP 200.

| Rubric item | Where it is | Diagram |
|---|---|---|
| Command | `nonprofit.patterns.command` | [command.png](diagrams/command.png) |
| Adapter | `nonprofit.patterns.adapter.payment`, `.adapter.social`, `nonprofit.vendor` | [adapter-payment.png](diagrams/adapter-payment.png), [adapter-social.png](diagrams/adapter-social.png) |
| Façade | `nonprofit.facade` | [facade.png](diagrams/facade.png) |
| Template Method | `nonprofit.patterns.template` | [template-method.png](diagrams/template-method.png) |
| State | `nonprofit.patterns.state` | [state.png](diagrams/state.png) |
| Proxy | `nonprofit.patterns.proxy`, `nonprofit.security` | [proxy.png](diagrams/proxy.png) |
| Admin pages | `/admin/history`, `/admin/users`, `/admin/audit`, `/admin/system` | section 8 |
| Core module management | donors, donations, volunteers, events, beneficiaries, messages, look-up tables | section 9 |
| All system working | `run.cmd`, `test.cmd` | section 10 |

Diagram conventions follow the course labs (Head First notation):

- `+` public, `-` private, `#` protected.
- Solid line with an open arrow: association. Hollow diamond: aggregation. Filled diamond:
  composition.
- Dashed open arrow: dependency. Dashed line with a hollow triangle: realization of an interface.
  Solid line with a hollow triangle: inheritance.
- Every hierarchy has an interface or abstract class at the top and at least two subclasses.
- No class prints to the console except the launcher `nonprofit.Main`.

Every diagram has a `.puml` source and rendered `.svg` and `.png` files in [diagrams/](diagrams/).

---

## 1. Architecture after Phase 2

![Architecture](diagrams/architecture.png)

A request goes through these classes in order:

1. `FrontController` checks that the user is signed in.
2. `Router` picks a controller.
3. The controller asks `FacadeSource` for a facade. It receives a `SecuredFacadeProxy` that
   wraps the one `NonProfitFacadeImpl`.
4. The façade calls the services, the commands and the `DataStore`.

Controllers import no service, no `DataStore` and no command class. `MvcSmokeTest` checks this
rule.

---

## 2. State: the event lifecycle

**Problem.** An event is *Planned*, *Open*, *Completed* or *Cancelled*. What may happen depends on
that status. Registration is allowed only while the event is open. A completed event cannot be
reopened. A cancelled event can only be reinstated. In Phase 1 these rules were `if (status ==
...)` checks spread over the services and pages.

**Solution.** Each status is a state class. `Event` delegates every lifecycle request to its
current state object. That object either performs the move or refuses it with a
`DomainException`.

| Role | Class |
|---|---|
| Context | `model.Event` (`state()`, `changeState`, `open()`, `postpone()`, `complete()`, `cancel()`) |
| State | `EventState` (interface) |
| Concrete states | `PlannedState`, `OpenState`, `CompletedState`, `CancelledState` |
| Shared state objects | `EventStates` (one instance per state, `of(status)`) |
| Client | `EventService` |

| State | Moves | Register | Check in | Assign volunteers | Log hours |
|---|---|:-:|:-:|:-:|:-:|
| Planned | open → Open, cancel → Cancelled | | | ✓ | |
| Open | complete → Completed, postpone → Planned, cancel → Cancelled | ✓ | ✓ | ✓ | ✓ |
| Completed | none (final) | | ✓ | | ✓ |
| Cancelled | postpone → Planned (reinstate) | | | | |

![State](diagrams/state.png)

**Where to see it.** On an event page, only the buttons that the current state allows are shown
(`transitions()`). If someone sends a refused move anyway, the page shows the state's error
message. The edit form cannot change the status. Tests: `StateTest` (11).

---

## 3. Template Method: printable documents

**Problem.** The foundation prints four documents: a donation receipt, an annual tax
statement, a volunteer certificate and an event attendance report. Each one has the same
letterhead, number, recipient, body, totals, signature and footer, in the same order. Only some
of these steps differ from one document to another.

**Solution.** `DocumentTemplate.generate()` is `final` and fixes the order of the steps. The steps
that differ are abstract methods. The optional steps are hooks with a default.

| Role | Class |
|---|---|
| Abstract class | `DocumentTemplate`: `generate()` (template method), abstract `kind()`, `documentNumber()`, `title()`, `addRecipient`, `addBody`, `addTotals`; hooks `checkIssuable()`, `issueDate()`, `closingMessage()`, `notes()`, `needsSignature()` |
| Concrete classes | `DonationReceiptDocument`, `TaxStatementDocument`, `VolunteerCertificateDocument`, `AttendanceReportDocument` |
| Product | `PrintedDocument` (rendered by `view.DocumentView`) |
| Client | `DocumentService` |

Examples of hooks in use:

- The certificate overrides `checkIssuable()`, so a volunteer with no hours is refused.
- The attendance report overrides `needsSignature()` to return `false`.

![Template Method](diagrams/template-method.png)

**Where to see it:**

- Donations › Receipt (`/donations/{id}/receipt`)
- Donor › Tax statement (`/donors/{id}/tax-statement`)
- Volunteer › Certificate (`/volunteers/{id}/certificate`)
- Event › Attendance report (`/events/{id}/attendance-report`)

Tests: `TemplateMethodTest` (8).

---

## 4. Adapter: payment gateways and social networks

**Problem.** Card gifts must be charged through a payment provider, and posts go to Facebook and
X. Each vendor has its own API:

- NilePay takes amounts in piasters and answers with numeric codes.
- PyramidCard takes a map of fields and answers `"APPROVED|ref"`.
- Facebook returns a `GraphResponse`.
- X throws an exception for texts over 280 characters.

The system should not depend on any of these APIs.

**Solution.** Each vendor class is wrapped in an adapter that implements the interface the system
already uses. The vendor classes in `nonprofit.vendor` are simulations, and their ids and tokens
are fake.

| Role | Payments | Social networks |
|---|---|---|
| Target | `PaymentGateway` (`charge(amount, currency, description): PaymentResult`) | `Channel` (Phase 1 Factory product, `send(address, subject, body)`) |
| Adapters | `NilePayAdapter`, `PyramidCardAdapter` | `FacebookPageAdapter`, `XPostAdapter` |
| Adaptees | `NilePaySdk`, `PyramidCardApi` | `FacebookGraphClient`, `XApiClient` |
| Client | `OnlineDonationMethod` (built by `DonationMethodFactory`) | `CommunicationService` (channels built by `ChannelFactory`) |

What each adapter converts:

- `NilePayAdapter` converts pounds to piasters and the response codes to a `PaymentResult`.
- `PyramidCardAdapter` builds the field map and parses `"APPROVED|ref"`.
- `XPostAdapter` shortens the text to 280 characters and keeps the signature. It turns
  `XApiException` into a failed delivery.

`PaymentGateways` holds both payment adapters. The setting `payment.gateway` chooses the current
one, and an admin can switch it at run time.

![Adapter – payments](diagrams/adapter-payment.png)

![Adapter – social networks](diagrams/adapter-social.png)

**Where to see it:**

- Record a donation with method *Online card*. A declined card is not recorded.
- Admin › System › Payment gateway switches between NilePay and PyramidCard.
- Messages & social › Post to Facebook/X.

Tests: `AdapterTest` (9).

---

## 5. Command: undoable actions and the action history

**Problem.** Staff make mistakes: a wrong status change, a volunteer assigned to the wrong event,
a deleted donation. The system needs an *Undo* and a list of what was done. "Mark everyone
present" must also act as one action.

**Solution.** Each user action is an object with `execute()` and `undo()`. The invoker runs the
command, keeps it in a history and undoes it later.

| Role | Class |
|---|---|
| Command | `Command` (`execute`, `undo`, `description`, `isUndoable`) |
| Concrete commands | `ChangeEventStateCommand`, `RegisterAttendeeCommand`, `SetAttendanceCommand`, `AssignVolunteerCommand`, `LogHoursCommand`, `MarkDonationReceivedCommand`, `DeleteDonationCommand`, `RecordDistributionCommand`, `SendEventReminderCommand` (not undoable) |
| Macro command | `MacroCommand` (runs all steps; if one fails, the finished steps are undone) |
| Invoker | `CommandInvoker` (`run`, `undoLast`, `history`; keeps the last 100 actions) |
| Receivers | `EventService`, `VolunteerService`, `DonationService`, `BeneficiaryService`, `CommunicationService` |
| Client | `NonProfitFacadeImpl` (creates the commands) |

`undoLast()` skips actions that cannot be undone, such as a sent reminder. If an undo no longer
fits the data, the invoker reports it and drops the action.

![Command](diagrams/command.png)

**Where to see it:**

- After a state change, assignment, attendance change or donation delete, the message at the top
  of the page has an **Undo** button.
- Event › "Mark everyone present" is a `MacroCommand`, and one Undo reverses all of it.
- Event › "Send reminder" is a non-undoable command.
- Admin › Action history lists every action.

Tests: `CommandTest` (11).

---

## 6. Façade: one entry point for the controllers

**Problem.** In Phase 1, each controller used several services, the `DataStore` and look-up
tables directly. For example, the event page needed `EventService`, `VolunteerService`, the
matcher and look-up names. Controllers knew too much, and Phase 2 adds commands and security
checks on top.

**Solution.** `NonProfitFacade` offers about 50 page-level operations. Each operation does what
one page needs. `NonProfitFacadeImpl` combines the subsystems. For example, `eventOverview(...)`
gathers the event, registrations, assignments, suggested volunteers and look-up names.

| Role | Class |
|---|---|
| Façade | `NonProfitFacade` (interface) and `NonProfitFacadeImpl` |
| Subsystem classes | `EventService`, `VolunteerService`, `DonationService`, `BeneficiaryService`, `CommunicationService`, `DocumentService`, `UserService`, `DataStore`, `CommandInvoker` |
| Clients | the 11 page controllers, through `FacadeSource` (`forRequest(Request)`) |

![Façade](diagrams/facade.png)

**Where to see it.** Open any controller in `nonprofit.controller`: each one imports only the
façade types. Tests: `FacadeTest` (6), plus the layer rule in `MvcSmokeTest`.

---

## 7. Proxy: role checks in front of the façade

**Problem.** Once there are accounts with roles, the system must check every operation. A
Viewer must not change data or see beneficiaries' personal data. Only an Admin may delete
records, manage look-up tables, manage users or open the admin pages. Putting these checks in
every controller or service would repeat them and make them easy to forget.

**Solution.** A protection proxy implements the same `NonProfitFacade` interface. It checks the
signed-in user's permission and then forwards the call to the real façade. A refused call never
reaches the real façade: the proxy throws `AccessDeniedException`, and the `Router` turns it into
a 403 page (GET) or an error message (POST).

| Role | Class |
|---|---|
| Subject | `NonProfitFacade` |
| Real subject | `NonProfitFacadeImpl` |
| Proxy | `SecuredFacadeProxy` (`real`, `user`, `require(Permission, what)`) |
| Supporting classes | `User`, `Role` (ADMIN, STAFF, VIEWER), `Permission` (VIEW, VIEW_PRIVATE, OPERATE, DELETE, ADMINISTER), `SessionManager`, `PasswordHasher` |
| Created by | `App`: for each request, `new SecuredFacadeProxy(facade, request.user())` |

| Role | Permissions |
|---|---|
| Admin | all |
| Staff | VIEW, VIEW_PRIVATE, OPERATE |
| Viewer | VIEW |

How sign-in is protected:

- Passwords are stored only as salted PBKDF2-HMAC-SHA256 hashes.
- The session cookie is `HttpOnly` and `SameSite=Strict`.
- Five wrong passwords lock the username for five minutes.
- A session ends after eight idle hours.

![Proxy](diagrams/proxy.png)

**Where to see it.** Sign in as `viewer` / `Viewer#2026`:

- The menu hides Beneficiaries, Messages & social, Users and roles, Audit log and System.
- Opening `/records/beneficiaries` directly returns 403.
- Pressing a button that changes data shows "Access denied: a Viewer account cannot …".

Tests: `ProxyTest` (12).

---

## 8. Admin pages

| Page | Who | What it does |
|---|---|---|
| Action history `/admin/history` | every role (Undo: Staff, Admin) | all commands, newest first, with Undo for the last undoable action |
| Users and roles `/admin/users` | Admin | create accounts, change role, reset password, deactivate. At least one active Admin account must remain. |
| Audit log `/admin/audit` | Admin | the Observer audit trail, filtered by action and searched by text |
| System `/admin/system` | Admin | record counts per table, settings (token/key/secret/password values hidden), live event counters, observer failures, payment-gateway switch, table of the patterns in the system |

Phase 2 also adds a search box to the lists of donors, volunteers, events, beneficiaries and
donations, and a status filter to the donation list. Tests: `AdminPagesTest` (7).

## 9. Core module management

These modules come from Phase 1 and are now reached through the façade and the proxy:

- **Donors and donations:** CRUD, payment methods (Factory), tax rules (Strategy), receipts and
  statements (Template Method).
- **Volunteers:** CRUD, skills, matching (Strategy), hours, certificates.
- **Events:** CRUD, lifecycle (State), registration, check-in, volunteer assignment, reminders
  (Command).
- **Beneficiaries:** CRUD, distributions, impact by need.
- **Messages and social:** audience strategies, decorators, channels (Factory + Adapter).
- **Look-up tables:** CRUD for 6 tables.

## 10. Running and testing

```bat
run.cmd          rem http://127.0.0.1:8080  (admin / Admin#2026, staff / Staff#2026, viewer / Viewer#2026)
test.cmd         rem 116 tests, OK
```

Data files from Phase 1 still open: the users table is created and the three sample accounts are
added on first start.
