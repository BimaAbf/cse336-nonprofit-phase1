package nonprofit.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** A volunteer with skills and the week days they are usually free. */
public class Volunteer extends Entity implements Editable {

    private static final long serialVersionUID = 1L;

    private String fullName = "";
    private String email = "";
    private String phone = "";
    private String status = "Active";
    private String availability = "";        // comma separated week days, e.g. "Fri,Sat"
    private String preferredLanguage = "en";
    private boolean consentEmail = true;
    private boolean consentSms = true;
    private boolean consentWhatsapp;
    private List<Long> skillIds = new ArrayList<>();
    private LocalDateTime createdAt = LocalDateTime.now().withNano(0);

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getStatus() { return status; }
    public boolean isActive() { return "Active".equals(status); }
    public String getAvailability() { return availability; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public boolean isConsentEmail() { return consentEmail; }
    public boolean isConsentSms() { return consentSms; }
    public boolean isConsentWhatsapp() { return consentWhatsapp; }
    public List<Long> getSkillIds() { return List.copyOf(skillIds); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Set<String> availableDays() {
        Set<String> days = new LinkedHashSet<>();
        Arrays.stream(availability.split(",")).map(String::trim).filter(d -> !d.isEmpty())
                .forEach(days::add);
        return days;
    }

    @Override
    public String get(String field) {
        return switch (field) {
            case "full_name" -> fullName;
            case "email" -> email;
            case "phone" -> phone;
            case "status" -> status;
            case "availability" -> availability;
            case "preferred_language" -> preferredLanguage;
            case "consent_email" -> String.valueOf(consentEmail);
            case "consent_sms" -> String.valueOf(consentSms);
            case "consent_whatsapp" -> String.valueOf(consentWhatsapp);
            case "skill_ids" -> Fields.join(skillIds);
            default -> throw new IllegalArgumentException("Unknown field " + field);
        };
    }

    @Override
    public void set(String field, String value) {
        switch (field) {
            case "full_name" -> fullName = Fields.text(value);
            case "email" -> email = Fields.text(value);
            case "phone" -> phone = Fields.text(value);
            case "status" -> status = Fields.text(value);
            case "availability" -> availability = Fields.text(value);
            case "preferred_language" -> preferredLanguage = Fields.text(value);
            case "consent_email" -> consentEmail = Fields.flag(value);
            case "consent_sms" -> consentSms = Fields.flag(value);
            case "consent_whatsapp" -> consentWhatsapp = Fields.flag(value);
            case "skill_ids" -> skillIds = Fields.ids(value);
            default -> throw new IllegalArgumentException("Unknown field " + field);
        }
    }

    @Override
    public String label() {
        return fullName;
    }
}
