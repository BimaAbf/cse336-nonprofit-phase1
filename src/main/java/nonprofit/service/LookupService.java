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
}
