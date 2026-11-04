package nonprofit.model;

import java.time.LocalDate;

/** A household helped by the organisation's programmes. */
public class Beneficiary extends Entity implements Editable {

    private static final long serialVersionUID = 1L;

    private String fullName = "";
    private String phone = "";
    private int householdSize = 1;
    private long needCategoryId;
    private String district = "";
    private String preferredLanguage = "ar";
    private boolean consentSms = true;
    private LocalDate registeredAt = LocalDate.now();
    private String notes = "";

    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public int getHouseholdSize() { return householdSize; }
    public long getNeedCategoryId() { return needCategoryId; }
    public String getDistrict() { return district; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public boolean isConsentSms() { return consentSms; }
    public LocalDate getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDate registeredAt) { this.registeredAt = registeredAt; }
    public String getNotes() { return notes; }

    @Override
    public String get(String field) {
        return switch (field) {
            case "full_name" -> fullName;
            case "phone" -> phone;
            case "household_size" -> String.valueOf(householdSize);
            case "need_category_id" -> needCategoryId == 0 ? "" : String.valueOf(needCategoryId);
            case "district" -> district;
            case "preferred_language" -> preferredLanguage;
            case "consent_sms" -> String.valueOf(consentSms);
            case "notes" -> notes;
            default -> throw new IllegalArgumentException("Unknown field " + field);
        };
    }

    @Override
    public void set(String field, String value) {
        switch (field) {
            case "full_name" -> fullName = Fields.text(value);
            case "phone" -> phone = Fields.text(value);
            case "household_size" -> householdSize = Fields.number(value);
            case "need_category_id" -> needCategoryId = Fields.id(value);
            case "district" -> district = Fields.text(value);
            case "preferred_language" -> preferredLanguage = Fields.text(value);
            case "consent_sms" -> consentSms = Fields.flag(value);
            case "notes" -> notes = Fields.text(value);
            default -> throw new IllegalArgumentException("Unknown field " + field);
        }
    }

    @Override
    public String label() {
        return fullName;
    }
}
