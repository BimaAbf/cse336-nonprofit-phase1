package nonprofit.model.spec;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nonprofit.core.NotFoundException;
import nonprofit.model.Beneficiary;
import nonprofit.model.Donor;
import nonprofit.model.Event;
import nonprofit.model.Volunteer;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.state.classes.EventStates;

import static nonprofit.model.spec.FieldSpec.Kind.CHECKBOX;
import static nonprofit.model.spec.FieldSpec.Kind.DATETIME;
import static nonprofit.model.spec.FieldSpec.Kind.DAYS;
import static nonprofit.model.spec.FieldSpec.Kind.EMAIL;
import static nonprofit.model.spec.FieldSpec.Kind.MONEY;
import static nonprofit.model.spec.FieldSpec.Kind.MULTI;
import static nonprofit.model.spec.FieldSpec.Kind.NUMBER;
import static nonprofit.model.spec.FieldSpec.Kind.SELECT;
import static nonprofit.model.spec.FieldSpec.Kind.TEXTAREA;

/** Form and list descriptions of the four entities edited through the generic CRUD pages. */
public final class EntitySpecs {

    public static final Map<String, String> LANGUAGES = ordered("en", "English", "ar", "Arabic");
    public static final Map<String, String> WEEK_DAYS = ordered("Sat", "Saturday", "Sun", "Sunday",
            "Mon", "Monday", "Tue", "Tuesday", "Wed", "Wednesday", "Thu", "Thursday", "Fri", "Friday");
    /** The event states (State pattern); the status is changed with the buttons on the event page. */
    public static final Map<String, String> EVENT_STATUSES = EventStates.labels();

    public static final EntitySpec DONORS = new EntitySpec("donors", "Donors", "Donor", List.of(
            FieldSpec.text("full_name", "Full name", true),
            FieldSpec.choice("donor_type", "Donor type", ordered("individual", "Individual",
                    "corporate", "Corporate")),
            FieldSpec.of("email", "Email", EMAIL),
            FieldSpec.text("phone", "Mobile (+20...)", false),
            FieldSpec.choice("preferred_language", "Preferred language", LANGUAGES),
            FieldSpec.lookupCode("preferred_channel", "Preferred channel",
                    LookupTable.COMMUNICATION_CHANNELS),
            FieldSpec.of("consent_email", "Agrees to receive email", CHECKBOX),
            FieldSpec.of("consent_sms", "Agrees to receive SMS", CHECKBOX),
            FieldSpec.of("consent_whatsapp", "Agrees to receive WhatsApp", CHECKBOX)),
            List.of("full_name", "donor_type", "email", "phone", "preferred_channel"),
            "/donors/", Donor::new);

    public static final EntitySpec VOLUNTEERS = new EntitySpec("volunteers", "Volunteers",
            "Volunteer", List.of(
            FieldSpec.text("full_name", "Full name", true),
            FieldSpec.of("email", "Email", EMAIL),
            FieldSpec.text("phone", "Mobile (+20...)", false),
            FieldSpec.choice("status", "Status", ordered("Active", "Active", "On leave", "On leave",
                    "Inactive", "Inactive")),
            FieldSpec.lookup("skill_ids", "Skills", MULTI, false, LookupTable.SKILLS),
            new FieldSpec("availability", "Available on", DAYS, false, null, false, WEEK_DAYS),
            FieldSpec.choice("preferred_language", "Preferred language", LANGUAGES),
            FieldSpec.of("consent_email", "Agrees to receive email", CHECKBOX),
            FieldSpec.of("consent_sms", "Agrees to receive SMS", CHECKBOX),
            FieldSpec.of("consent_whatsapp", "Agrees to receive WhatsApp", CHECKBOX)),
            List.of("full_name", "status", "availability", "skill_ids", "phone"),
            "/volunteers/", Volunteer::new);

    public static final EntitySpec EVENTS = new EntitySpec("events", "Events", "Event", List.of(
            FieldSpec.text("title", "Title", true),
            FieldSpec.lookup("event_type_id", "Event type", SELECT, true, LookupTable.EVENT_TYPES),
            FieldSpec.readOnly("status", "Status", EVENT_STATUSES),
            new FieldSpec("start_at", "Starts at", DATETIME, true, null, false, Map.of()),
            FieldSpec.text("location", "Location", false),
            FieldSpec.of("capacity", "Capacity (seats)", NUMBER),
            FieldSpec.of("ticket_price", "Ticket price (EGP, 0 = free)", MONEY),
            FieldSpec.lookup("required_skill_ids", "Skills needed from volunteers", MULTI, false,
                    LookupTable.SKILLS),
            FieldSpec.of("description", "Description", TEXTAREA)),
            List.of("title", "event_type_id", "status", "start_at", "location", "capacity"),
            "/events/", Event::new);

    public static final EntitySpec BENEFICIARIES = new EntitySpec("beneficiaries", "Beneficiaries",
            "Beneficiary", List.of(
            FieldSpec.text("full_name", "Full name", true),
            FieldSpec.text("phone", "Mobile (+20...)", false),
            FieldSpec.of("household_size", "Household size", NUMBER),
            FieldSpec.lookup("need_category_id", "Main need", SELECT, true, LookupTable.NEED_CATEGORIES),
            FieldSpec.text("district", "District", false),
            FieldSpec.choice("preferred_language", "Preferred language", LANGUAGES),
            FieldSpec.of("consent_sms", "Agrees to receive SMS", CHECKBOX),
            FieldSpec.of("notes", "Notes", TEXTAREA)),
            List.of("full_name", "need_category_id", "household_size", "district"),
            "/beneficiaries/", Beneficiary::new);

    public static final List<EntitySpec> ALL = List.of(DONORS, VOLUNTEERS, EVENTS, BENEFICIARIES);

    private EntitySpecs() {
    }

    public static EntitySpec byKey(String key) {
        return ALL.stream().filter(s -> s.key().equals(key)).findFirst()
                .orElseThrow(() -> new NotFoundException("Unknown record type '" + key + "'"));
    }

    private static Map<String, String> ordered(String... pairs) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        return map;
    }
}
