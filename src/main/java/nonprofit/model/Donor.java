package nonprofit.model;

/** A person or company that gives money. */
public class Donor extends Entity {
    public String fullName = "";
    public String donorType = "individual";
    public String email = "";
    public String phone = "";
    public String language = "en";
    public boolean consentEmail = true;
    public boolean consentSms;
}
