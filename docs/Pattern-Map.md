# Pattern Map - Phase 1 rubric

Every Phase 1 rubric line, where it is in the code, the test that proves it, and what to say in 30
seconds. Paths are relative to `src/main/java/nonprofit/`. Every pattern class starts with a
`PATTERN: ... | ROLE: ... | WHY: ...` comment.

| Rubric line (marks) | Where (files) | Key classes | Proved by test | Diagram |
|---|---|---|---|---|
| Class diagram (1) | `docs/diagrams/*.puml`, `.svg`, `.png` | domain + one per pattern + MVC | rendered and checked by eye | `domain-class-diagram.png` |
| Strategy (0.5) | `patterns/strategy/communication/`, `patterns/strategy/tax/`, `patterns/strategy/matching/` | `CommunicationStrategy` (4 impl.), `TaxDeductionStrategy` (3 impl.), `MatchingStrategy` (3 impl.) + contexts `CommunicationService`, `DonationService`, `VolunteerMatcher` | `StrategyTest` (8 tests) | `strategy-*.png` |
| Observer (0.5) | `patterns/observer/` | `EventBus` (Subject), `Observer`, `DomainEvent`, `Events.*`, `AuditLogObserver`, `DashboardCounters`, `Notifiers.*`, `ObserverWiring` | `ObserverTest` (6 tests) | `observer.png` |
| Decorator (0.5) | `patterns/decorator/` | `Message`, `TextMessage`, `MessageDecorator`, `BrandingDecorator`, `ArabicTranslationDecorator`, `SignatureDecorator`, `TrackingDecorator`, `UnsubscribeFooterDecorator` | `DecoratorTest` (6 tests) | `decorator.png` |
| Factory (0.5) | `patterns/factory/donation/`, `patterns/factory/channel/`, `config/settings.properties` | `DonationMethodFactory` -> 5 `DonationMethod` products; `ChannelFactory` -> 4 `Channel` products | `FactoryTest` (9 tests) | `factory.png` |
| Singleton (0.5) | `patterns/singleton/Configuration.java`, `patterns/observer/EventBus.java` | `Configuration.getInstance()`, `EventBus.getInstance()` (double-checked locking, `volatile`) | `SingletonTest` (5 tests, incl. 40-thread race) | `singleton.png` |
| MVC (0.5) | `model/` (+ `model/service/`), `view/`, `controller/` | `FrontController`, `Router`, `*Controller`, `*View(s)`, entities, `Repository`, `DataStore`, services | `MvcSmokeTest` (11 tests: layer rules, 204 pages return 200, 404s, CRUD flows, restart persistence) | `mvc-packages.png` |
| Client requirements (0.5) | `docs/Client-Requirements.md` (+ `.html`, `.pdf`) | basic BR-01..18, interview guide, ASSUMED answers, ER-01..15 | - | - |
| CRUD look-up tables (0.5) | `model/repository/LookupTable.java`, `model/service/LookupService.java`, `controller/LookupController.java`, `view/LookupViews.java` | 6 tables: donation types, payment methods, skills, event types, need categories, communication channels | `LookupCrudTest` (6 tests) | - |

## 30-second talking points

**Class diagram.** "The domain diagram shows the main model classes and the six look-up tables with
attributes and multiplicities: a donor makes many donations, each with one type and one payment
method; an event has many registrations and assignments. Each pattern has its own small diagram,
and the MVC diagram shows how a request flows from the browser to the controller, service,
repository and back through a view."

**Strategy.** "Three families. The communication strategy is picked by recipient kind: donors get
branded tracked email, beneficiaries get private Arabic SMS. The tax strategy is picked by the
donation type's tax rule, which the admin edits in a look-up table. The matching strategy is
picked by the coordinator in a drop-down on the event page; `VolunteerMatcher.setStrategy()`
swaps it at run time. Adding a rule is one new class."

**Observer.** "Services only publish events on the `EventBus`, for example `DonationReceived`.
Observers react independently: the audit log writes a line, the dashboard counter increases, and
the thank-you notifier sends a message. `ObserverWiring` is the only place that decides who
listens. A broken observer is caught, so it cannot cancel the donation."

**Decorator.** "A message is wrapped at run time: Arabic translation, branding, signature,
tracking link, unsubscribe footer. Each decorator is a `Message` and has a `Message`, so they nest
in any order. The strategy chooses the stack per audience and channel, which avoids a subclass
for every combination."

**Factory.** "`DonationMethodFactory.create("cheque")` returns the cheque product, which requires
a cheque number and leaves the gift pledged. The key comes from the payment method row and the
class name from `settings.properties`, so the factory is configuration-driven: re-mapping a key
changes behaviour without code changes. `ChannelFactory` does the same for email, SMS, WhatsApp
and social channels."

**Singleton.** "`Configuration` and `EventBus` have private constructors and a static
`getInstance()` with double-checked locking on a `volatile` field, so even 40 threads racing
create exactly one instance; the test proves it. One configuration and one event bus are what
the whole app must share."

**MVC.** "Model = entities, repositories and services (`model`); View = classes that only turn
data into HTML (`view`); Controller = classes that read the request, call a service and pick a
view (`controller`). Tests enforce it: the model never imports view or controller, views never
change data, and controllers contain no page markup."

**Client requirements.** "Basic requirements come from the brief. I wrote an interview guide for
three stakeholder groups. The extended requirements (Arabic, consent, WhatsApp, pledges, privacy,
impact figures) are traced to the answers, and each has a status." *(Use the real answers you
collected, not the ASSUMED ones.)*

**CRUD look-up tables.** "Six reference tables share one model (`LookupItem`), one service, one
controller and three views. Admins add, rename, re-order, deactivate and delete entries. Codes are
validated and unique, a row still used by a record cannot be deleted, inactive rows disappear from
forms, and every change is audited. The `processor` and `tax rule` columns drive the Factory and
the Strategy."
