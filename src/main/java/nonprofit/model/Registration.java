package nonprofit.model;

/** One attendee ticket for an event. */
public class Registration extends Entity {
    public long eventId;
    public String attendeeName = "";
    public String attendeeEmail = "";
    public String ticketCode = "";
    public boolean attended;
}
