package nonprofit.model;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Value object: one person a message can be sent to, whatever list they come from.
 * The communication strategies work on Recipients, so donors, volunteers, beneficiaries and
 * attendees are handled the same way while keeping their kind.
 */
public record Recipient(String kind, long id, String name, String email, String phone,
                        String language, Set<String> consents, String preferredChannel) {

    public Recipient {
        consents = Set.copyOf(consents);
    }

    /** The person agreed to this channel and we have an address for it. */
    public boolean accepts(String channel) {
        return consents.contains(channel) && !addressFor(channel).isBlank();
    }

    public String addressFor(String channel) {
        return "email".equals(channel) ? email : phone;
    }

    public static Recipient of(Donor d) {
        return new Recipient("donor", d.getId(), d.getFullName(), d.getEmail(), d.getPhone(),
                d.getPreferredLanguage(),
                consents(d.isConsentEmail(), d.isConsentSms(), d.isConsentWhatsapp()),
                d.getPreferredChannel());
    }

    public static Recipient of(Volunteer v) {
        return new Recipient("volunteer", v.getId(), v.getFullName(), v.getEmail(), v.getPhone(),
                v.getPreferredLanguage(),
                consents(v.isConsentEmail(), v.isConsentSms(), v.isConsentWhatsapp()), "email");
    }

    public static Recipient of(Beneficiary b) {
        return new Recipient("beneficiary", b.getId(), b.getFullName(), "", b.getPhone(),
                b.getPreferredLanguage(), consents(false, b.isConsentSms(), false), "sms");
    }

    /** Registering for an event is consent to receive messages about that event. */
    public static Recipient of(EventRegistration r) {
        return new Recipient("attendee", r.getId(), r.getAttendeeName(), r.getAttendeeEmail(),
                r.getAttendeePhone(), "en",
                consents(!r.getAttendeeEmail().isBlank(), !r.getAttendeePhone().isBlank(), false),
                "email");
    }

    private static Set<String> consents(boolean email, boolean sms, boolean whatsapp) {
        Set<String> channels = new LinkedHashSet<>();
        if (email) {
            channels.add("email");
        }
        if (sms) {
            channels.add("sms");
        }
        if (whatsapp) {
            channels.add("whatsapp");
        }
        return channels;
    }
}
