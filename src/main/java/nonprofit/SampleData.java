package nonprofit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import nonprofit.core.Money;
import nonprofit.model.AuditEntry;
import nonprofit.model.Beneficiary;
import nonprofit.model.Distribution;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.Event;
import nonprofit.model.EventRegistration;
import nonprofit.model.Fields;
import nonprofit.model.LookupItem;
import nonprofit.model.Volunteer;
import nonprofit.model.VolunteerAssignment;
import nonprofit.model.repository.DataStore;
import nonprofit.model.repository.LookupTable;

/**
 * Realistic but FICTITIOUS sample data: no real people, emails use example.com and phones the
 * +20 100 000 xxxx range. It is written straight into the repositories, so it does not trigger
 * observers (no thank-you messages are sent for historic sample donations).
 */
public final class SampleData {

    private static final String[] FIRST = {"Mona", "Karim", "Salma", "Omar", "Nadia", "Youssef", "Laila",
        "Hassan", "Dina", "Tarek", "Rana", "Sherif", "Heba", "Amr", "Farida", "Ziad", "Yasmin", "Khaled",
        "Nour", "Adham"};
    private static final String[] LAST = {"Samir", "Fawzy", "Lotfy", "Ezzat", "Ragab", "Helmy", "Shawky",
        "Nassar", "Barakat", "Wahba", "Sabry", "Mansour", "Ghaly", "Zaki", "Kamel"};
    private static final String[] DISTRICTS = {"Shubra", "Imbaba", "Ain Shams", "Helwan", "Matareya",
        "Dar El Salam", "Bulaq"};

    private final DataStore store;
    private final Random random = new Random(336);   // fixed seed: same data on every machine
    private final LocalDate today = LocalDate.now();
    private final Iterator<String> names;

    private SampleData(DataStore store) {
        this.store = store;
        List<String> all = new ArrayList<>();
        for (String first : FIRST) {
            for (String last : LAST) {
                all.add(first + " " + last);
            }
        }
        Collections.shuffle(all, random);
        this.names = all.iterator();
    }

    public static void load(DataStore store) {
        store.inBatch(() -> new SampleData(store).loadAll());
    }

    private void loadAll() {
        lookups();
        List<Donor> donors = donors();
        donations(donors);
        List<Volunteer> volunteers = volunteers();
        List<Event> events = events();
        registrationsAndAssignments(events, volunteers);
        beneficiariesAndDistributions();
        store.audit().add(new AuditEntry(LocalDateTime.now(), "SampleDataLoaded", "Fictitious sample data loaded"));
    }

    private void lookups() {
        lookup(LookupTable.DONATION_TYPES, "general", "General fund", "الصندوق العام", "full");
        lookup(LookupTable.DONATION_TYPES, "zakat", "Zakat", "زكاة", "full");
        lookup(LookupTable.DONATION_TYPES, "sadaqah", "Sadaqah", "صدقة", "full");
        lookup(LookupTable.DONATION_TYPES, "sponsorship", "Child education sponsorship", "كفالة تعليم طفل", "full");
        lookup(LookupTable.DONATION_TYPES, "in_kind_goods", "In-kind goods", "تبرع عيني", "in_kind");
        lookup(LookupTable.DONATION_TYPES, "gala_ticket", "Gala dinner ticket", "تذكرة حفل خيري", "benefit");
        lookup(LookupTable.PAYMENT_METHODS, "card", "Online card", "بطاقة إلكترونية", "online");
        lookup(LookupTable.PAYMENT_METHODS, "wallet", "Mobile wallet", "محفظة موبايل", "online");
        lookup(LookupTable.PAYMENT_METHODS, "cheque", "Cheque", "شيك", "cheque");
        lookup(LookupTable.PAYMENT_METHODS, "cash", "Cash at office", "نقداً بالمقر", "offline");
        lookup(LookupTable.PAYMENT_METHODS, "transfer", "Bank transfer", "تحويل بنكي", "offline");
        lookup(LookupTable.PAYMENT_METHODS, "goods", "Goods drop-off", "تسليم بضائع", "in_kind");
        lookup(LookupTable.PAYMENT_METHODS, "pledge", "Pledge (promise to pay)", "تعهد بالتبرع", "pledge");
        String[][] skills = {{"first_aid", "First aid", "إسعافات أولية"}, {"teaching", "Teaching", "تدريس"},
            {"logistics", "Logistics", "لوجستيات"}, {"translation", "Translation", "ترجمة"},
            {"photography", "Photography", "تصوير"}, {"event_hosting", "Event hosting", "تنظيم فعاليات"},
            {"driving", "Driving", "قيادة سيارات"}, {"cooking", "Cooking", "طهي"},
            {"data_entry", "Data entry", "إدخال بيانات"}};
        for (String[] s : skills) {
            lookup(LookupTable.SKILLS, s[0], s[1], s[2], "");
        }
        lookup(LookupTable.EVENT_TYPES, "fundraiser", "Fundraiser", "حفل جمع تبرعات", "");
        lookup(LookupTable.EVENT_TYPES, "workshop", "Workshop", "ورشة عمل", "");
        lookup(LookupTable.EVENT_TYPES, "outreach", "Community outreach", "توعية مجتمعية", "");
        lookup(LookupTable.EVENT_TYPES, "food_drive", "Food drive", "حملة غذاء", "");
        lookup(LookupTable.EVENT_TYPES, "medical_convoy", "Medical convoy", "قافلة طبية", "");
        lookup(LookupTable.NEED_CATEGORIES, "food", "Food security", "أمن غذائي", "");
        lookup(LookupTable.NEED_CATEGORIES, "education", "Education", "تعليم", "");
        lookup(LookupTable.NEED_CATEGORIES, "health", "Health", "صحة", "");
        lookup(LookupTable.NEED_CATEGORIES, "housing", "Housing", "سكن", "");
        lookup(LookupTable.NEED_CATEGORIES, "livelihood", "Livelihood", "سبل العيش", "");
        lookup(LookupTable.COMMUNICATION_CHANNELS, "email", "Email", "بريد إلكتروني", "direct");
        lookup(LookupTable.COMMUNICATION_CHANNELS, "sms", "SMS", "رسائل SMS", "direct");
        lookup(LookupTable.COMMUNICATION_CHANNELS, "whatsapp", "WhatsApp", "واتساب", "direct");
        lookup(LookupTable.COMMUNICATION_CHANNELS, "facebook", "Facebook page", "فيسبوك", "social");
        lookup(LookupTable.COMMUNICATION_CHANNELS, "x", "X (Twitter)", "إكس", "social");
    }

    private void lookup(LookupTable table, String code, String name, String nameAr, String extra) {
        int order = (store.lookup(table).count() + 1) * 10;
        store.lookup(table).add(new LookupItem(code, name, nameAr, order, extra));
    }

    private long id(LookupTable table, String code) {
        return store.lookupByCode(table, code).getId();
    }

    private List<Donor> donors() {
        List<Donor> donors = new ArrayList<>();
        for (int n = 0; n < 12; n++) {
            boolean arabic = n % 3 == 2;
            Donor donor = new Donor();
            donor.set("full_name", n == 0 ? "Delta Foods Co. (sample)" : n == 1 ? "Sunrise Pharma (sample)" : names.next());
            donor.set("donor_type", n < 2 ? "corporate" : "individual");
            donor.set("email", "donor" + (n + 1) + "@example.com");
            donor.set("phone", String.format("+20 100 000 01%02d", n));
            donor.set("preferred_language", arabic ? "ar" : "en");
            donor.set("preferred_channel", arabic ? "whatsapp" : "email");
            donor.set("consent_email", String.valueOf(n != 5));
            donor.set("consent_sms", String.valueOf(n % 2 == 0));
            donor.set("consent_whatsapp", String.valueOf(arabic));
            donor.setCreatedAt(today.minusMonths(14 - n).atTime(10, 0));
            donors.add(store.donors().add(donor));
        }
        return donors;
    }

    private void donations(List<Donor> donors) {
        String[][] plans = {{"general", "card"}, {"zakat", "transfer"}, {"sadaqah", "cash"}, {"sponsorship", "wallet"},
            {"general", "cheque"}, {"in_kind_goods", "goods"}, {"gala_ticket", "card"}, {"general", "pledge"}};
        int[] amounts = {250, 500, 750, 1000, 1500, 2500, 5000, 10000, 25000};
        for (int n = 0; n < 30; n++) {
            String type = plans[n % plans.length][0];
            String method = plans[n % plans.length][1];
            Donation donation = new Donation();
            donation.setDonorId(donors.get(n % donors.size()).getId());
            donation.setAmount(Money.of(amounts[random.nextInt(amounts.length)]));
            donation.setDonationTypeId(id(LookupTable.DONATION_TYPES, type));
            donation.setPaymentMethodId(id(LookupTable.PAYMENT_METHODS, method));
            donation.setStatus((method.equals("cheque") || method.equals("pledge")) && n > 20 ? "Pledged" : "Received");
            donation.setDonationDate(today.minusDays(3 + n * 11L));
            donation.setReference(switch (method) {
                case "cheque" -> "CHQ-" + (40100 + n);
                case "goods" -> n % 16 == 0 ? "" : String.format("APR-%03d", n);
                case "card" -> String.format("SIM-TXN-SEED%04d", n);
                default -> "";
            });
            if (type.equals("in_kind_goods")) {
                donation.setInKindDescription("School bags and stationery");
            }
            if (type.equals("gala_ticket")) {
                donation.setBenefitValue(new BigDecimal("1200"));
            }
            store.donations().add(donation);
        }
    }

    private List<Volunteer> volunteers() {
        String[] days = {"Fri,Sat", "Sat", "Thu,Fri", "Sun,Mon,Tue", "Fri", "Sat,Sun", "Wed,Thu"};
        List<LookupItem> skills = store.lookupItems(LookupTable.SKILLS);
        List<Volunteer> volunteers = new ArrayList<>();
        for (int n = 0; n < 14; n++) {
            List<Long> chosen = new ArrayList<>();
            while (chosen.size() < 2 + n % 2) {
                long skill = skills.get(random.nextInt(skills.size())).getId();
                if (!chosen.contains(skill)) {
                    chosen.add(skill);
                }
            }
            Volunteer volunteer = new Volunteer();
            volunteer.set("full_name", names.next());
            volunteer.set("email", "volunteer" + (n + 1) + "@example.com");
            volunteer.set("phone", String.format("+20 100 000 02%02d", n));
            volunteer.set("status", n == 13 ? "On leave" : "Active");
            volunteer.set("availability", days[n % days.length]);
            volunteer.set("preferred_language", n % 4 == 3 ? "ar" : "en");
            volunteer.set("consent_whatsapp", String.valueOf(n % 3 == 0));
            volunteer.set("skill_ids", Fields.join(chosen));
            volunteer.setCreatedAt(today.minusMonths(10 - n % 6).atTime(9, 0));
            volunteers.add(store.volunteers().add(volunteer));
        }
        return volunteers;
    }

    private List<Event> events() {
        return List.of(
                event("Winter Blanket Drive", "food_drive", "Open", 10, 10, "Shubra community hall", 40, 0,
                        "Collect and distribute blankets before winter.", "logistics", "driving"),
                event("Annual Charity Gala", "fundraiser", "Open", 24, 19, "Nile view hotel ballroom", 120, 1500,
                        "Dinner and auction for the education fund.", "event_hosting", "photography"),
                event("First Aid Workshop for Parents", "workshop", "Planned", 38, 11, "Foundation training room",
                        25, 0, "", "first_aid", "teaching"),
                event("Medical Convoy - Helwan", "medical_convoy", "Planned", 52, 8, "Helwan youth centre", 200, 0,
                        "", "first_aid", "driving", "translation"),
                event("Ramadan Food Boxes Packing", "food_drive", "Completed", -30, 9, "Warehouse, Ain Shams", 60, 0,
                        "", "logistics", "cooking"),
                event("School Supplies Outreach", "outreach", "Cancelled", -12, 10, "Imbaba primary school", 30, 0,
                        "", "teaching"));
    }

    private Event event(String title, String type, String status, int inDays, int hour, String location,
                        int capacity, int price, String description, String... skills) {
        List<Long> skillIds = new ArrayList<>();
        for (String skill : skills) {
            skillIds.add(id(LookupTable.SKILLS, skill));
        }
        Event event = new Event();
        event.set("title", title);
        event.set("event_type_id", String.valueOf(id(LookupTable.EVENT_TYPES, type)));
        event.set("status", status);
        event.set("start_at", today.plusDays(inDays).atTime(hour, 0).toString());
        event.set("location", location);
        event.set("capacity", String.valueOf(capacity));
        event.set("ticket_price", String.valueOf(price));
        event.set("description", description);
        event.set("required_skill_ids", Fields.join(skillIds));
        return store.events().add(event);
    }

    private void registrationsAndAssignments(List<Event> events, List<Volunteer> volunteers) {
        for (int n = 0; n < 9; n++) {
            Event event = events.get(n % 2);
            store.registrations().add(new EventRegistration(event.getId(), names.next(),
                    "guest" + (n + 1) + "@example.com", "", String.format("EV%d-SEED%02d", event.getId(), n)));
        }
        int[] hours = {4, 5, 6, 8};
        for (Volunteer volunteer : volunteers.subList(0, 5)) {
            VolunteerAssignment assignment = new VolunteerAssignment(volunteer.getId(), events.get(4).getId(),
                    "balanced", new BigDecimal("60"));
            assignment.setHours(BigDecimal.valueOf(hours[random.nextInt(hours.length)]));
            store.assignments().add(assignment);
        }
    }

    private void beneficiariesAndDistributions() {
        List<LookupItem> needs = store.lookupItems(LookupTable.NEED_CATEGORIES);
        List<Beneficiary> beneficiaries = new ArrayList<>();
        for (int n = 0; n < 12; n++) {
            Beneficiary b = new Beneficiary();
            b.set("full_name", names.next());
            b.set("phone", String.format("+20 100 000 03%02d", n));
            b.set("household_size", String.valueOf(2 + n % 6));
            b.set("need_category_id", String.valueOf(needs.get(n % needs.size()).getId()));
            b.set("district", DISTRICTS[n % DISTRICTS.length]);
            b.set("preferred_language", n == 4 ? "en" : "ar");
            b.set("consent_sms", String.valueOf(n != 7));
            b.setRegisteredAt(today.minusDays(200 - n * 9L));
            beneficiaries.add(store.beneficiaries().add(b));
        }
        String[] items = {"Food box", "School kit", "Medical voucher", "Blanket", "Rent support"};
        int[] values = {450, 300, 250, 180, 1500};
        for (int n = 0; n < 22; n++) {
            store.distributions().add(new Distribution(beneficiaries.get(n % beneficiaries.size()).getId(),
                    items[n % items.length], 1 + n % 3, BigDecimal.valueOf(values[n % values.length]),
                    today.minusDays(5 + n * 7L)));
        }
    }
}
