package nonprofit.model;

/** A person or household that receives help. */
public class Beneficiary extends Entity {
    public String fullName = "";
    public String phone = "";
    public String needCategory = "";
    public int householdSize = 1;
    public String language = "ar";
    public boolean consentSms = true;
}
