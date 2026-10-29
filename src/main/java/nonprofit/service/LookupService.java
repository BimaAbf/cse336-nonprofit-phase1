package nonprofit.service;

import java.util.ArrayList;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Beneficiary;
import nonprofit.model.Donation;
import nonprofit.model.Event;
import nonprofit.model.LookupItem;
import nonprofit.model.Volunteer;
import nonprofit.repository.DataStore;

/** Maintains the lookup tables (donation types, skills, ...). */
public class LookupService {

    public static final String[] TABLES = {"donation_types", "payment_methods", "skills",
        "event_types", "need_categories", "communication_channels"};

    private DataStore store;

    public LookupService(DataStore store) {
        this.store = store;
    }

    public List<LookupItem> items(String table) {
        List<LookupItem> result = new ArrayList<LookupItem>();
        for (LookupItem i : store.lookups.all()) {
            if (i.table.equals(table)) {
                result.add(i);
            }
        }
        return result;
    }

    public List<LookupItem> active(String table) {
        List<LookupItem> result = new ArrayList<LookupItem>();
        for (LookupItem i : items(table)) {
            if (i.active) {
                result.add(i);
            }
        }
        return result;
    }

    public LookupItem add(String table, String code, String name, String extra) {
        if (code == null || code.trim().length() == 0 || name == null || name.trim().length() == 0) {
            throw new DomainException("Code and name are required");
        }
        for (LookupItem i : items(table)) {
            if (i.code.equals(code.trim())) {
                throw new DomainException("Code already exists: " + code);
            }
        }
        LookupItem item = new LookupItem();
        item.table = table;
        item.code = code.trim();
        item.name = name.trim();
        item.extra = extra == null ? "" : extra.trim();
        return store.lookups.add(item);
    }

    public void update(LookupItem i) {
        if (i.name.trim().length() == 0) {
            throw new DomainException("Name is required");
        }
        store.lookups.update(i);
    }

    public void delete(long id) {
        LookupItem item = store.lookups.get(id);
        if (isUsed(item)) {
            throw new DomainException("Cannot delete: " + item.code + " is in use");
        }
        store.lookups.delete(id);
    }

    public LookupItem byCode(String table, String code) {
        for (LookupItem i : items(table)) {
            if (i.code.equals(code)) {
                return i;
            }
        }
        throw new DomainException("Unknown " + table + " code: " + code);
    }

    private boolean isUsed(LookupItem item) {
        String t = item.table;
        String c = item.code;
        if (t.equals("donation_types") || t.equals("payment_methods")) {
            return donationUses(t, c);
        }
        if (t.equals("skills")) {
            return skillUsed(c);
        }
        if (t.equals("event_types")) {
            for (Event e : store.events.all()) {
                if (e.eventType.equals(c)) {
                    return true;
                }
            }
        }
        if (t.equals("need_categories")) {
            for (Beneficiary b : store.beneficiaries.all()) {
                if (b.needCategory.equals(c)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean donationUses(String table, String code) {
        for (Donation d : store.donations.all()) {
            if (table.equals("donation_types") && d.donationType.equals(code)) {
                return true;
            }
            if (table.equals("payment_methods") && d.paymentMethod.equals(code)) {
                return true;
            }
        }
        return false;
    }

    private boolean skillUsed(String code) {
        for (Volunteer v : store.volunteers.all()) {
            if (Lists.contains(v.skills, code)) {
                return true;
            }
        }
        for (Event e : store.events.all()) {
            if (Lists.contains(e.requiredSkills, code)) {
                return true;
            }
        }
        return false;
    }
}
