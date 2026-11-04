# Client Requirements - Non-Profit Management System

**Course:** CSE336 Design Patterns - Phase 1

**Team:** 23P0279 Ibrahim Ahmed Mohamed Aly; 23P0314 Omar Ahmed Shabaan; 23P0286 Marwan Haitham

**Organisation (fictitious):** Nour Community Foundation, Cairo

> **Honesty note - read first.** Section 2 is taken from the assignment brief. Sections 3 and 4
> contain an interview guide and **ASSUMED** answers. They were **not** collected from real people:
> they are plausible answers written to show how extended requirements are derived. Before
> submission, the student must interview at least one real person per stakeholder group, write
> their real answers in place of every `ASSUMED` block, and adjust section 5 to match.

---

## 1. Purpose and scope

The system helps a small non-profit manage donations, volunteers, events, beneficiaries and
communication from one local admin web application. Phase 1 covers the design (class diagrams),
the Phase 1 design patterns (Strategy, Observer, Decorator, Factory, Singleton, MVC) and the CRUD
of the look-up tables. All money is in Egyptian pounds (EGP) with two decimals.

## 2. Basic requirements (from the brief)

Status: **Done** = implemented and tested in this build; **Partial** = a simple version exists;
**Later** = out of the Phase 1 build.

| ID | Requirement | Status | Where in the system |
|----|-------------|--------|---------------------|
| BR-01 | Record donors (people and companies) | Done | Donors page (generic CRUD) |
| BR-02 | Record donations: donor, amount, type | Done | Donations > Record a donation |
| BR-03 | Flexible donation methods: online, cheque, in-kind (plus cash/transfer, pledge) | Done | `DonationMethodFactory` + payment methods look-up |
| BR-04 | Receipts and tax documents | Done | Receipt page per donation, annual tax statement per donor (printable HTML) |
| BR-05 | Volunteers with skills and availability | Done | Volunteers page |
| BR-06 | Assign volunteers to events by qualification and preference | Done | Event page > Suggested volunteers (matching strategies) |
| BR-07 | Track volunteer hours | Done | Hours per assignment on the event page; total on the volunteer page |
| BR-08 | Volunteer certificates | Later | Phase 2 (document generation) |
| BR-09 | Create, manage and track events (fundraisers, workshops, outreach) | Done | Events page + event types look-up |
| BR-10 | Registration, ticketing and attendance | Done | Event page: register, ticket code, check-in |
| BR-11 | Event reminders and communications | Partial | Changes to an event notify attendees and volunteers automatically; reminders are sent manually from the Communication page |
| BR-12 | Beneficiaries and their needs | Done | Beneficiaries page + need categories look-up |
| BR-13 | Track distribution of resources and services | Done | Beneficiary page > Record a distribution |
| BR-14 | Monitor and evaluate programme impact | Partial | Impact page: households, people, distributions, aid value per need |
| BR-15 | Communicate with donors, volunteers, beneficiaries | Done | Communication page + automatic notifications |
| BR-16 | Email, SMS and other channels | Done (simulated) | Email, SMS, WhatsApp channels write to `data/outbox.txt` |
| BR-17 | Social media integration | Done (simulated) | Facebook / X posts from the Communication page |
| BR-18 | Flexible, maintainable, reusable design with design patterns | Done | See `docs/Pattern-Map.md` |

## 3. Requirements interview guide

Use one 20-minute interview per person. Ask the questions, write the answers word for word, then
ask "Is there anything that annoys you in the way this works today?".

### 3.1 Donor (individual or company representative)

1. How do you usually give: online, cash at the office, cheque, goods, or a promise to pay later?
2. Do you need a receipt? For what (tax return, company accounts, personal record)?
3. Which language do you prefer for messages: Arabic, English, both?
4. Which channel do you accept: email, SMS, WhatsApp? Which ones do you *not* want?
5. How often do you want to hear from the organisation, and about what?
6. Have you ever pledged an amount and paid later? How should we remind you?
7. Would you give monthly if it were easy?
8. What information about the impact of your gift would you like to see?

### 3.2 Volunteer coordinator

1. How do you find volunteers for an event today?
2. Which matters more when choosing: skills, availability, or the volunteer's own preference? Does it depend on the event?
3. How do you tell volunteers about a change of time or place at short notice?
4. Which skills do you track? Who should be able to change that list?
5. How are hours recorded, and who needs the totals?
6. How do you handle volunteers who are on leave or inactive?
7. What does a volunteer need to receive after an event (thanks, certificate, hours)?

### 3.3 Programme manager

1. Which needs do your beneficiaries have (food, education, health, housing, livelihood...)?
2. What do you distribute, and how do you value it?
3. How do you contact beneficiaries, and what must *not* be sent to them?
4. Which figures do you report to donors and the board?
5. Who may see beneficiary data?
6. How often do categories, items or programme names change?

## 4. Answers - ASSUMED (replace with real interviews)

### 4.1 Donor - ASSUMED

> `ASSUMED` (to be replaced): "I give by card or mobile wallet, and my company pays by cheque. I
> need an official receipt with the deductible amount for my tax return; for the gala ticket only
> the part above the dinner should count. Messages in Arabic, by WhatsApp; email is fine for
> receipts; never SMS adverts. Sometimes I promise an amount in Ramadan and pay later. I would like
> to know how many families my gift reached. I would give monthly if it happened automatically."

### 4.2 Volunteer coordinator - ASSUMED

> `ASSUMED` (to be replaced): "For the medical convoy I need first aid and drivers first; for food
> drives I just need whoever is free on Friday. When the time or place changes I have to reach
> everybody fast, so SMS or WhatsApp, not email. I want to change the skills list myself without
> asking IT. Hours are needed for the annual report. Volunteers on leave must not be suggested."

### 4.3 Programme manager - ASSUMED

> `ASSUMED` (to be replaced): "Families are grouped by main need. We give food boxes, school kits,
> medical vouchers and rent support, each with a value in EGP. Beneficiaries only get short SMS in
> Arabic, and only if they agreed; no tracking links, no marketing. The board wants households
> reached, people reached and value distributed per need. Auditors ask us to show what changed and
> when. Only staff should see beneficiary records. Categories change once or twice a year."

## 5. Extended requirements (derived from the ASSUMED answers)

| ID | Extended requirement | Source | Status | Implementation |
|----|----------------------|--------|--------|----------------|
| ER-01 | Messages in the recipient's language (Arabic or English); look-up entries have an Arabic name | 4.1, 4.3 | Done | `ArabicTranslationDecorator`, `nameAr` on every look-up row |
| ER-02 | Per-channel consent (email / SMS / WhatsApp); people without consent are never contacted and the skip is logged | 4.1, 4.3 | Done | consent fields, `Recipient.accepts()`, `no_consent` status in the message log |
| ER-03 | Every non-urgent message says how to unsubscribe | 4.1 | Done | `UnsubscribeFooterDecorator` |
| ER-04 | WhatsApp as a channel | 4.1, 4.2 | Done (simulated) | `WhatsAppChannel` via `ChannelFactory` |
| ER-05 | Pledge tracking: record a promise, mark it received later; dashboard shows the pledged total | 4.1 | Done | `PledgeDonationMethod`, "Mark received", dashboard card |
| ER-06 | Receipts show the tax-deductible amount by gift type (full, appraised goods, gala minus benefit) | 4.1 | Done | tax `Strategy` chosen by the donation type's tax rule |
| ER-07 | Coordinator chooses the matching rule per event (skills, availability, balanced); inactive volunteers excluded | 4.2 | Done | matching `Strategy`, `VolunteerMatcher` |
| ER-08 | Urgent changes reach volunteers on a fast channel | 4.2 | Done | `VolunteerCommunicationStrategy` (urgent -> WhatsApp/SMS), `EventChangeNotifier` |
| ER-09 | Admins edit reference lists (skills, event types, need categories, channels, payment methods, donation types) without code changes | 4.2, 4.3 | Done | Look-up tables admin pages |
| ER-10 | Beneficiary privacy: SMS only, no branding, no tracking link | 4.3 | Done | `BeneficiaryCommunicationStrategy` |
| ER-11 | Impact figures per need category: households, people, distributions, value | 4.1, 4.3 | Done | Impact page |
| ER-12 | Every change is recorded in an audit log | 4.3 | Done | `AuditLogObserver` |
| ER-13 | Monthly recurring donations | 4.1 | Later | not in Phase 1 |
| ER-14 | Automatic shift reminder 24 h before an event | 4.2 | Later | manual message today |
| ER-15 | Login with roles (who may see beneficiary data) | 4.3 | Later | Phase 2 (protection proxy); the app is local only today |

## 6. Non-functional requirements

| ID | Requirement | How it is met |
|----|-------------|---------------|
| NF-01 | Runs on one Windows PC, no internet, one command | `run.cmd`; JDK only; server bound to 127.0.0.1 |
| NF-02 | Data survives restarts | `data/nonprofit.dat` saved after every change |
| NF-03 | Money is exact | `BigDecimal` with two decimals, EGP |
| NF-04 | No real personal data in the sample | fictitious names, `example.com` emails, `+20 100 000 xxxx` phones |
| NF-05 | No message really leaves the computer | all channels write to `data/outbox.txt` |
| NF-06 | New payment methods, channels or audiences need little code | Factory + configuration; Strategy per audience |

## 7. What the student must still do

1. Interview a real donor, a real volunteer coordinator and a real programme manager with section 3.
2. Replace the three `ASSUMED` blocks in section 4 with their real answers (name the role, not the person, if they prefer).
3. Update section 5: keep, change or remove each ER line so it matches what they really said.
4. Regenerate the HTML/PDF copy (`python tools/build_docs.py`) or export this file from any Markdown editor.
