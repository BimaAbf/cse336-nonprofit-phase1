package nonprofit.model;

/** Who a message is addressed to, built from any person record. */
public class Recipient {
    public String kind;
    public long id;
    public String name = "";
    public String email = "";
    public String phone = "";
    public String language = "en";
    public boolean consentEmail;
    public boolean consentSms;

    public static Recipient of(Donor d) {
        Recipient r = new Recipient();
        r.kind = "donor";
        r.id = d.id;
        r.name = d.fullName;
        r.email = d.email;
        r.phone = d.phone;
        r.language = d.language;
        r.consentEmail = d.consentEmail;
        r.consentSms = d.consentSms;
        return r;
    }

    public static Recipient of(Volunteer v) {
        Recipient r = new Recipient();
        r.kind = "volunteer";
        r.id = v.id;
        r.name = v.fullName;
        r.email = v.email;
        r.phone = v.phone;
        r.language = v.language;
        r.consentEmail = v.consentEmail;
        r.consentSms = v.consentSms;
        return r;
    }

    public static Recipient of(Beneficiary b) {
        Recipient r = new Recipient();
        r.kind = "beneficiary";
        r.id = b.id;
        r.name = b.fullName;
        r.phone = b.phone;
        r.language = b.language;
        r.consentSms = b.consentSms;
        return r;
    }

    public static Recipient of(Registration g) {
        Recipient r = new Recipient();
        r.kind = "attendee";
        r.id = g.id;
        r.name = g.attendeeName;
        r.email = g.attendeeEmail;
        r.consentEmail = true;
        return r;
    }
}
