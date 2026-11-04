# Phase 1 - short explanation sheet

One section per Phase 1 item: what it is, where it is, how this system uses it, a likely examiner
question with an answer, and what to click in the running app (`run.cmd`, then
http://127.0.0.1:8080).

## Strategy
- **What:** a family of interchangeable algorithms behind one interface; the context holds one and can swap it.
- **Where:** `patterns/strategy/communication`, `.../tax`, `.../matching`.
- **Here:** who gets which channel and decorators; how much of a gift is deductible; how volunteers are ranked.
- **Question:** "Why not a `switch` on the recipient type?" **Answer:** each rule lives in its own class, so adding an audience or a tax rule adds a class and touches no existing code (open/closed), and each rule is tested alone.
- **Demo:** open *Events > Winter Blanket Drive*, change *Matching strategy* from Balanced to Skills to Availability: the ranking changes. Open a donor: the *Deductible* column shows the rule applied.

## Observer
- **What:** a subject keeps a list of observers and notifies them when something happens.
- **Where:** `patterns/observer` (`EventBus`, `Observer`, `Events`, `ObserverWiring`).
- **Here:** a recorded donation, registration, assignment or distribution triggers the audit log, the dashboard counters and a message.
- **Question:** "What happens if an observer throws an exception?" **Answer:** `EventBus.publish()` catches it, logs it and continues, so the donation is still saved and the other observers still run (tested).
- **Demo:** *Donations > Record a donation* (online card) -> the dashboard *Live activity* shows `DonationReceived`, the audit log has a line, *Messages & social* shows the thank-you.

## Decorator
- **What:** wrap an object in objects of the same interface to add behaviour at run time.
- **Where:** `patterns/decorator`.
- **Here:** a plain `TextMessage` is wrapped with Arabic translation, branding, signature, tracking and unsubscribe text.
- **Question:** "How is this different from inheritance?" **Answer:** inheritance fixes the combination at compile time (one subclass per combination); decorators are combined per message at run time, in any order.
- **Demo:** open a beneficiary, record a distribution, then open *Messages & social* and expand the SMS: Arabic on top, English below, unsubscribe line, no tracking link. Compare with a donor email (branding + tracking link).

## Factory
- **What:** an object whose job is to create other objects, so clients do not name concrete classes.
- **Where:** `patterns/factory/donation`, `patterns/factory/channel`, `config/settings.properties`.
- **Here:** the payment method's processor picks the `DonationMethod`; the channel code picks the `Channel`.
- **Question:** "What does configuration-driven mean here?" **Answer:** the mapping key -> class name is in `settings.properties` and the key is in a look-up table, so an admin can add "Instapay" as an online payment method without code; `FactoryTest` re-maps a key and gets another product.
- **Demo:** *Look-up tables > Payment methods* shows the processor column. Record a donation by *Cheque* without a number: it is rejected; with a number it is *Pledged*.

## Singleton
- **What:** a class with exactly one instance and a global access point.
- **Where:** `patterns/singleton/Configuration.java`, `patterns/observer/EventBus.java`.
- **Here:** one configuration and one event bus for the whole process.
- **Question:** "Is it thread-safe?" **Answer:** yes: private constructor, `volatile` field, double-checked locking in `getInstance()`; `SingletonTest` lets 40 threads race and checks that only one instance exists.
- **Demo:** show `Configuration.getInstance()` in the code; change `organisation.name` in `config/settings.properties`, restart: every page, receipt and message uses the new name.

## MVC
- **What:** Model (data and rules), View (presentation), Controller (input handling) kept apart.
- **Where:** `model` + `model/service`, `view`, `controller` (`FrontController` receives every request).
- **Here:** e.g. `DonationController` reads the form, calls `DonationService.record()`, then shows `DonationViews`.
- **Question:** "Where would you change the look of the receipt?" **Answer:** only in `view/DonationViews.receipt()` and `PrintLayout`; no controller or model changes.
- **Demo:** *Donations > Receipt* (view) and point at the three packages in the IDE.

## Client requirements
- **What / where:** `docs/Client-Requirements.md`: basic requirements from the brief, interview guide, answers, extended requirements with status.
- **Important:** the answers in the file are marked `ASSUMED`. Replace them with real interviews before submitting.

## CRUD look-up tables
- **What / where:** six admin-managed reference tables (`LookupTable`, `LookupService`, `LookupController`, `LookupViews`).
- **Question:** "Why not hard-code the list of skills?" **Answer:** the organisation changes them; admins edit them without a developer, and two of the tables drive the Factory and the Strategy.
- **Demo:** *Look-up tables > Volunteer skills > New entry*; deactivate it and see it disappear from the volunteer form; try to delete *General fund* (in use): refused.
