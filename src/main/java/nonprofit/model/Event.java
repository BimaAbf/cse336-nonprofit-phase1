package nonprofit.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import nonprofit.core.DomainException;
import nonprofit.core.Money;
import nonprofit.patterns.state.classes.EventStates;
import nonprofit.patterns.state.interfaces.EventState;

/**
 * A fundraiser, workshop or outreach activity.
 * PATTERN: State | ROLE: Context. The event delegates every lifecycle action (open, postpone,
 * complete, cancel) and every "is this allowed now?" question to its current EventState object.
 * Only the state's name is stored, so saved data stays a simple text value.
 */
public class Event extends Entity implements Editable {

    private static final long serialVersionUID = 1L;

    private String title = "";
    private long eventTypeId;
    private String status = "Planned";
    private LocalDateTime startAt;
    private String location = "";
    private int capacity = 50;
    private BigDecimal ticketPrice = Money.ZERO;
    private String description = "";
    private List<Long> requiredSkillIds = new ArrayList<>();

    public String getTitle() { return title; }
    public long getEventTypeId() { return eventTypeId; }
    public String getStatus() { return status; }
    public boolean isOpen() { return state() == EventStates.OPEN; }

    // ---------------------------------------------------------------- State pattern: Context
    /** The current state object, found from the stored state name. */
    public EventState state() {
        return EventStates.of(status);
    }

    /** Called by the state objects when they move the event on (and by undo to restore one). */
    public void changeState(EventState next) {
        this.status = next.name();
    }

    public void open() { state().open(this); }
    public void postpone() { state().postpone(this); }
    public void complete() { state().complete(this); }
    public void cancel() { state().cancel(this); }

    public void requireRegistrationOpen() {
        require(state().canRegister(), "Registration is closed");
    }

    public void requireCheckIn() {
        require(state().canCheckIn(), "Attendance cannot be recorded");
    }

    public void requireVolunteerAssignment() {
        require(state().canAssignVolunteers(), "Volunteers cannot be assigned");
    }

    public void requireHoursLogging() {
        require(state().canLogHours(), "Hours cannot be logged yet");
    }

    private void require(boolean allowed, String what) {
        if (!allowed) {
            throw new DomainException(what + ": the event is '" + state().label() + "'.");
        }
    }
    public LocalDateTime getStartAt() { return startAt; }
    public String getLocation() { return location; }
    public int getCapacity() { return capacity; }
    public BigDecimal getTicketPrice() { return ticketPrice; }
    public String getDescription() { return description; }
    public List<Long> getRequiredSkillIds() { return List.copyOf(requiredSkillIds); }

    /** Short English week-day name of the start date, e.g. "Fri" (matches volunteer availability). */
    public String weekday() {
        return startAt == null ? "" : startAt.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
    }

    public String startText() {
        return startAt == null ? "" : startAt.toString().replace('T', ' ');
    }

    @Override
    public String get(String field) {
        return switch (field) {
            case "title" -> title;
            case "event_type_id" -> eventTypeId == 0 ? "" : String.valueOf(eventTypeId);
            case "status" -> status;
            case "start_at" -> startAt == null ? "" : startAt.toString();
            case "location" -> location;
            case "capacity" -> String.valueOf(capacity);
            case "ticket_price" -> ticketPrice.toPlainString();
            case "description" -> description;
            case "required_skill_ids" -> Fields.join(requiredSkillIds);
            default -> throw new IllegalArgumentException("Unknown field " + field);
        };
    }

    @Override
    public void set(String field, String value) {
        switch (field) {
            case "title" -> title = Fields.text(value);
            case "event_type_id" -> eventTypeId = Fields.id(value);
            case "status" -> status = EventStates.of(Fields.text(value)).name();
            case "start_at" -> startAt = parseDateTime(value);
            case "location" -> location = Fields.text(value);
            case "capacity" -> capacity = Fields.number(value);
            case "ticket_price" -> ticketPrice = Money.of(value);
            case "description" -> description = Fields.text(value);
            case "required_skill_ids" -> requiredSkillIds = Fields.ids(value);
            default -> throw new IllegalArgumentException("Unknown field " + field);
        }
    }

    private static LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("'" + value + "' is not a date and time");
        }
    }

    @Override
    public String label() {
        return title;
    }
}
