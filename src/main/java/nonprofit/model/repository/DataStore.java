package nonprofit.model.repository;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nonprofit.core.NotFoundException;
import nonprofit.model.AuditEntry;
import nonprofit.model.Beneficiary;
import nonprofit.model.Distribution;
import nonprofit.model.Donation;
import nonprofit.model.Donor;
import nonprofit.model.Event;
import nonprofit.model.EventRegistration;
import nonprofit.model.LookupItem;
import nonprofit.model.Message;
import nonprofit.model.User;
import nonprofit.model.Volunteer;
import nonprofit.model.VolunteerAssignment;

/**
 * All repositories, kept in memory and saved to one file (data/nonprofit.dat) after every
 * change, so CRUD data survives a restart. No database driver is needed.
 * The file is written to a temporary file first and then moved, so a crash during saving can
 * never leave a half-written data file.
 */
public final class DataStore {

    /** Everything that is persisted. */
    private static final class Tables implements Serializable {
        private static final long serialVersionUID = 1L;
        final Repository<Donor> donors = new Repository<>("Donor");
        final Repository<Donation> donations = new Repository<>("Donation");
        final Repository<Volunteer> volunteers = new Repository<>("Volunteer");
        final Repository<Event> events = new Repository<>("Event");
        final Repository<EventRegistration> registrations = new Repository<>("Registration");
        final Repository<VolunteerAssignment> assignments = new Repository<>("Assignment");
        final Repository<Beneficiary> beneficiaries = new Repository<>("Beneficiary");
        final Repository<Distribution> distributions = new Repository<>("Distribution");
        final Repository<Message> messages = new Repository<>("Message");
        final Repository<AuditEntry> audit = new Repository<>("AuditEntry");
        final Map<LookupTable, Repository<LookupItem>> lookups = new EnumMap<>(LookupTable.class);
        /** Added in Phase 2: null when an older data file is read, see the DataStore constructor. */
        Repository<User> users = new Repository<>("User");

        Tables() {
            for (LookupTable table : LookupTable.values()) {
                lookups.put(table, new Repository<>(table.title()));
            }
        }
    }

    private final Path file;
    private final Tables tables;
    private boolean batching;

    private DataStore(Path file, Tables tables) {
        this.file = file;
        this.tables = tables;
        if (tables.users == null) {
            tables.users = new Repository<>("User");
        }
        Runnable save = this::saveUnlessBatching;
        for (Repository<?> repository : repositories()) {
            repository.onChange(save);
        }
    }

    public static DataStore open(Path file) {
        if (!Files.exists(file)) {
            return new DataStore(file, new Tables());
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            return new DataStore(file, (Tables) in.readObject());
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Cannot read " + file + " (delete it to start again)", e);
        }
    }

    public synchronized void save() {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temporary))) {
                out.writeObject(tables);
            }
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot save " + file, e);
        }
    }

    /** Run many changes and save once at the end (used when loading the sample data). */
    public synchronized void inBatch(Runnable work) {
        batching = true;
        try {
            work.run();
        } finally {
            batching = false;
            save();
        }
    }

    private void saveUnlessBatching() {
        if (!batching) {
            save();
        }
    }

    private List<Repository<?>> repositories() {
        List<Repository<?>> all = new ArrayList<>(List.of(
                tables.donors, tables.donations, tables.volunteers, tables.events,
                tables.registrations, tables.assignments, tables.beneficiaries,
                tables.distributions, tables.messages, tables.audit, tables.users));
        all.addAll(tables.lookups.values());
        return all;
    }

    public Path file() { return file; }
    public Repository<Donor> donors() { return tables.donors; }
    public Repository<Donation> donations() { return tables.donations; }
    public Repository<Volunteer> volunteers() { return tables.volunteers; }
    public Repository<Event> events() { return tables.events; }
    public Repository<EventRegistration> registrations() { return tables.registrations; }
    public Repository<VolunteerAssignment> assignments() { return tables.assignments; }
    public Repository<Beneficiary> beneficiaries() { return tables.beneficiaries; }
    public Repository<Distribution> distributions() { return tables.distributions; }
    public Repository<Message> messages() { return tables.messages; }
    public Repository<AuditEntry> audit() { return tables.audit; }
    public Repository<User> users() { return tables.users; }

    /** Number of rows in each table, for the System admin page. */
    public Map<String, Integer> tableSizes() {
        Map<String, Integer> sizes = new LinkedHashMap<>();
        sizes.put("Donors", tables.donors.count());
        sizes.put("Donations", tables.donations.count());
        sizes.put("Volunteers", tables.volunteers.count());
        sizes.put("Events", tables.events.count());
        sizes.put("Registrations", tables.registrations.count());
        sizes.put("Volunteer assignments", tables.assignments.count());
        sizes.put("Beneficiaries", tables.beneficiaries.count());
        sizes.put("Distributions", tables.distributions.count());
        sizes.put("Messages", tables.messages.count());
        sizes.put("Audit entries", tables.audit.count());
        sizes.put("User accounts", tables.users.count());
        tables.lookups.forEach((table, repository) -> sizes.put("Look-up: " + table.title(), repository.count()));
        return sizes;
    }

    public Repository<LookupItem> lookup(LookupTable table) {
        return tables.lookups.get(table);
    }

    /** Look-up rows in display order (sort order, then name). */
    public List<LookupItem> lookupItems(LookupTable table) {
        return lookup(table).all(Comparator.comparingInt(LookupItem::getSortOrder)
                .thenComparing(LookupItem::getName));
    }

    public LookupItem lookupByCode(LookupTable table, String code) {
        return lookup(table).where(item -> item.getCode().equals(code)).stream().findFirst()
                .orElseThrow(() -> new NotFoundException("No '" + code + "' in " + table.title()));
    }

    /** id -> name of a look-up table, so views show names instead of numbers. */
    public Map<Long, String> lookupNames(LookupTable table) {
        Map<Long, String> names = new LinkedHashMap<>();
        lookupItems(table).forEach(item -> names.put(item.getId(), item.getName()));
        return names;
    }
}
