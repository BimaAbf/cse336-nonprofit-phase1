package nonprofit.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import nonprofit.model.Beneficiary;
import nonprofit.model.Distribution;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.Event;
import nonprofit.model.LookupItem;
import nonprofit.model.Registration;
import nonprofit.model.Volunteer;
import nonprofit.repository.DataStore;

/** Fictitious sample data, written straight into the repositories (no events). */
public class SampleData {

    public static void load(DataStore store) {
        lookups(store);
        donors(store);
        volunteers(store);
        events(store);
        beneficiaries(store);
        donations(store);
    }

    private static void lookup(DataStore s, String table, String code, String name, String extra) {
        LookupItem i = new LookupItem();
        i.table = table;
        i.code = code;
        i.name = name;
        i.extra = extra;
        s.lookups.add(i);
    }

    private static void lookups(DataStore s) {
        String[] types = {"general", "zakat", "sadaqah", "sponsorship", "in_kind_goods", "gala_ticket"};
        String[] typeNames = {"General fund", "Zakat", "Sadaqah", "Child sponsorship", "In-kind goods", "Gala ticket"};
        String[] rules = {"full", "full", "full", "full", "in_kind", "benefit"};
        for (int i = 0; i < types.length; i++) {
            lookup(s, "donation_types", types[i], typeNames[i], rules[i]);
        }
        String[] pay = {"card", "wallet", "cheque", "cash", "goods", "pledge"};
        String[] payNames = {"Online card", "Mobile wallet", "Cheque", "Cash at office", "Goods drop-off", "Pledge"};
        String[] procs = {"online", "online", "cheque", "offline", "in_kind", "pledge"};
        for (int i = 0; i < pay.length; i++) {
            lookup(s, "payment_methods", pay[i], payNames[i], procs[i]);
        }
        simple(s, "skills", "first_aid,teaching,logistics,translation,photography,driving");
        simple(s, "event_types", "fundraiser,workshop,outreach,food_drive,medical_convoy,gala");
        simple(s, "need_categories", "food,education,health,housing,livelihood,clothing");
        lookup(s, "communication_channels", "email", "Email", "direct");
        lookup(s, "communication_channels", "sms", "SMS", "direct");
        lookup(s, "communication_channels", "whatsapp", "WhatsApp", "direct");
        lookup(s, "communication_channels", "facebook", "Facebook page", "social");
        lookup(s, "communication_channels", "x", "X (Twitter)", "social");
        lookup(s, "communication_channels", "linkedin", "LinkedIn", "social");
    }

    private static void simple(DataStore s, String table, String codes) {
        String[] list = codes.split(",");
        for (int i = 0; i < list.length; i++) {
            String name = list[i].substring(0, 1).toUpperCase() + list[i].substring(1).replace('_', ' ');
            lookup(s, table, list[i], name, "");
        }
    }

    private static void donors(DataStore s) {
        String[] names = {"Mona Samir", "Karim Fawzy", "Salma Lotfy", "Omar Ezzat", "Nadia Ragab", "Delta Trading Co"};
        for (int i = 0; i < names.length; i++) {
            Donor d = new Donor();
            d.fullName = names[i];
            d.email = "donor" + (i + 1) + "@example.com";
            d.phone = "+20 100 000 10" + (i + 10);
            d.donorType = i == 5 ? "company" : "individual";
            d.consentSms = i % 2 == 0;
            d.consentEmail = i != 3;
            s.donors.add(d);
        }
    }

    private static void volunteers(DataStore s) {
        String[] names = {"Hassan Helmy", "Dina Shawky", "Tarek Nassar", "Rana Barakat", "Sherif Wahba"};
        String[] skills = {"first_aid,driving", "teaching,translation", "logistics,driving", "photography", "first_aid,teaching"};
        String[] days = {"Fri,Sat", "Sat", "Thu,Fri", "Sun,Mon", "Fri"};
        for (int i = 0; i < names.length; i++) {
            Volunteer v = new Volunteer();
            v.fullName = names[i];
            v.email = "volunteer" + (i + 1) + "@example.com";
            v.phone = "+20 100 000 20" + (i + 10);
            v.skills = skills[i];
            v.availability = days[i];
            s.volunteers.add(v);
        }
    }

    private static void events(DataStore s) {
        String[] titles = {"Winter Gala Dinner", "First Aid Workshop", "Ramadan Food Drive"};
        String[] types = {"fundraiser", "workshop", "food_drive"};
        String[] skills = {"photography", "first_aid", "logistics,driving"};
        for (int i = 0; i < titles.length; i++) {
            Event e = new Event();
            e.title = titles[i];
            e.eventType = types[i];
            e.requiredSkills = skills[i];
            e.date = LocalDate.now().plusDays(10 + 14 * i);
            e.location = "Cairo community hall " + (i + 1);
            e.capacity = 40 + 10 * i;
            e.ticketPrice = new BigDecimal(i == 0 ? "500.00" : "0.00");
            s.events.add(e);
        }
        String[] guests = {"Laila Mansour", "Amr Zaki", "Farida Kamel"};
        for (int i = 0; i < guests.length; i++) {
            Registration r = new Registration();
            r.eventId = 1;
            r.attendeeName = guests[i];
            r.attendeeEmail = "guest" + (i + 1) + "@example.com";
            r.ticketCode = "T1-" + (i + 1);
            s.registrations.add(r);
        }
    }

    private static void beneficiaries(DataStore s) {
        String[] names = {"Fatma Ali", "Mahmoud Saeed", "Zeinab Hamed", "Ibrahim Nabil"};
        String[] needs = {"food", "education", "health", "housing"};
        for (int i = 0; i < names.length; i++) {
            Beneficiary b = new Beneficiary();
            b.fullName = names[i];
            b.phone = "+20 100 000 30" + (i + 10);
            b.needCategory = needs[i];
            b.householdSize = 3 + i;
            s.beneficiaries.add(b);
        }
        Distribution d = new Distribution();
        d.beneficiaryId = 1;
        d.item = "Food box";
        d.quantity = 2;
        d.unitValue = new BigDecimal("150.00");
        s.distributions.add(d);
    }

    private static void donations(DataStore s) {
        String[] types = {"general", "zakat", "sadaqah", "in_kind_goods", "gala_ticket", "sponsorship"};
        String[] pay = {"card", "wallet", "cash", "goods", "card", "pledge"};
        String[] status = {"Received", "Received", "Received", "Received", "Received", "Pledged"};
        String[] amounts = {"1250.50", "3000.00", "400.00", "900.00", "500.00", "2000.00"};
        for (int i = 0; i < types.length; i++) {
            Donation d = new Donation();
            d.donorId = i + 1;
            d.donationType = types[i];
            d.paymentMethod = pay[i];
            d.status = status[i];
            d.amount = new BigDecimal(amounts[i]);
            d.receiptNo = String.format("R-%04d", i + 1);
            d.reference = i == 3 ? "APP-77" : "";
            d.benefitValue = i == 4 ? new BigDecimal("200.00") : new BigDecimal("0.00");
            d.date = LocalDate.now().minusDays(5 * (i + 1));
            s.donations.add(d);
        }
    }
}
