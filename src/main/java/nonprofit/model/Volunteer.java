package nonprofit.model;

/** A volunteer; skills and availability are comma lists. */
public class Volunteer extends Entity {
    public String fullName = "";
    public String email = "";
    public String phone = "";
    public String skills = "";
    public String availability = "";
    public String language = "en";
    public boolean consentEmail = true;
    public boolean consentSms = true;
}
