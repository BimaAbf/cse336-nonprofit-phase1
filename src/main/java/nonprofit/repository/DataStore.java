package nonprofit.repository;

import nonprofit.model.Assignment;
import nonprofit.model.AuditEntry;
import nonprofit.model.Beneficiary;
import nonprofit.model.Distribution;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.Event;
import nonprofit.model.LookupItem;
import nonprofit.model.MessageLog;
import nonprofit.model.Registration;
import nonprofit.model.Volunteer;

/** All repositories in one place (memory only). */
public class DataStore {
    public final Repository<Donor> donors = new Repository<Donor>();
    public final Repository<Donation> donations = new Repository<Donation>();
    public final Repository<Volunteer> volunteers = new Repository<Volunteer>();
    public final Repository<Event> events = new Repository<Event>();
    public final Repository<Registration> registrations = new Repository<Registration>();
    public final Repository<Assignment> assignments = new Repository<Assignment>();
    public final Repository<Beneficiary> beneficiaries = new Repository<Beneficiary>();
    public final Repository<Distribution> distributions = new Repository<Distribution>();
    public final Repository<MessageLog> messages = new Repository<MessageLog>();
    public final Repository<AuditEntry> audit = new Repository<AuditEntry>();
    public final Repository<LookupItem> lookups = new Repository<LookupItem>();
}
