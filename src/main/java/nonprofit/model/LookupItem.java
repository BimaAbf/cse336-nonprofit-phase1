package nonprofit.model;

/** One row of a look-up table (donation_types, skills, ...). */
public class LookupItem extends Entity {
    public String table = "";
    public String code = "";
    public String name = "";
    public boolean active = true;
    public String extra = "";
}
