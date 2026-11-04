package nonprofit.model;

/**
 * One row of a look-up table (donation types, payment methods, skills...). `extra` holds the
 * table's own column, e.g. the tax rule of a donation type or the processor of a payment method.
 */
public class LookupItem extends Entity {

    private static final long serialVersionUID = 1L;

    private String code = "";
    private String name = "";
    private String nameAr = "";
    private boolean active = true;
    private int sortOrder;
    private String extra = "";

    public LookupItem() {
    }

    public LookupItem(String code, String name, String nameAr, int sortOrder, String extra) {
        this.code = code;
        this.name = name;
        this.nameAr = nameAr;
        this.sortOrder = sortOrder;
        this.extra = extra;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = Fields.text(code).toLowerCase(); }
    public String getName() { return name; }
    public void setName(String name) { this.name = Fields.text(name); }
    public String getNameAr() { return nameAr; }
    public void setNameAr(String nameAr) { this.nameAr = Fields.text(nameAr); }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public String getExtra() { return extra; }
    public void setExtra(String extra) { this.extra = Fields.text(extra); }
}
