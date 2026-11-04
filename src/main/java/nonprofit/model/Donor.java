package nonprofit.model;

import java.time.LocalDateTime;

/** A person or company that gives to the organisation. */
public class Donor extends Entity implements Editable {

    private static final long serialVersionUID = 1L;

    private String fullName = "";
    private String donorType = "individual";
    private String email = "";
    private String phone = "";
    private String preferredLanguage = "en";
    private String preferredChannel = "email";
    private boolean consentEmail = true;
    private boolean consentSms;
    private boolean consentWhatsapp;
    private LocalDateTime createdAt = LocalDateTime.now().withNano(0);

    public String getFullName() { return fullName; }
    public String getDonorType() { return donorType; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public String getPreferredChannel() { return preferredChannel; }
    public boolean isConsentEmail() { return consentEmail; }
    public boolean isConsentSms() { return consentSms; }
    public boolean isConsentWhatsapp() { return consentWhatsapp; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String get(String field) {
        return switch (field) {
            case "full_name" -> fullName;
            case "donor_type" -> donorType;
            case "email" -> email;
            case "phone" -> phone;
            case "preferred_language" -> preferredLanguage;
            case "preferred_channel" -> preferredChannel;
            case "consent_email" -> String.valueOf(consentEmail);
            case "consent_sms" -> String.valueOf(consentSms);
            case "consent_whatsapp" -> String.valueOf(consentWhatsapp);
            default -> throw new IllegalArgumentException("Unknown field " + field);
        };
    }

    @Override
    public void set(String field, String value) {
        switch (field) {
            case "full_name" -> fullName = Fields.text(value);
            case "donor_type" -> donorType = Fields.text(value);
            case "email" -> email = Fields.text(value);
            case "phone" -> phone = Fields.text(value);
            case "preferred_language" -> preferredLanguage = Fields.text(value);
            case "preferred_channel" -> preferredChannel = Fields.text(value);
            case "consent_email" -> consentEmail = Fields.flag(value);
            case "consent_sms" -> consentSms = Fields.flag(value);
            case "consent_whatsapp" -> consentWhatsapp = Fields.flag(value);
            default -> throw new IllegalArgumentException("Unknown field " + field);
        }
    }

    @Override
    public String label() {
        return fullName;
    }
}
