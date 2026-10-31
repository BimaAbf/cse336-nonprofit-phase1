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
}
