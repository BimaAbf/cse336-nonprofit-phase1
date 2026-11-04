package nonprofit.model;

import java.time.LocalDateTime;

/** A ticket for one attendee of one event; attendance is checked in on the day. */
public class EventRegistration extends Entity {

    private static final long serialVersionUID = 1L;

    private final long eventId;
    private final String attendeeName;
    private final String attendeeEmail;
    private final String attendeePhone;
    private final String ticketCode;
    private boolean attended;
    private final LocalDateTime registeredAt = LocalDateTime.now().withNano(0);

    public EventRegistration(long eventId, String name, String email, String phone, String ticketCode) {
        this.eventId = eventId;
        this.attendeeName = Fields.text(name);
        this.attendeeEmail = Fields.text(email);
        this.attendeePhone = Fields.text(phone);
        this.ticketCode = ticketCode;
    }

    public long getEventId() { return eventId; }
    public String getAttendeeName() { return attendeeName; }
    public String getAttendeeEmail() { return attendeeEmail; }
    public String getAttendeePhone() { return attendeePhone; }
    public String getTicketCode() { return ticketCode; }
    public boolean isAttended() { return attended; }
    public void setAttended(boolean attended) { this.attended = attended; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
}
