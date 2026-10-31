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
}
