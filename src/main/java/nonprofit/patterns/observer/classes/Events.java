package nonprofit.patterns.observer.classes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import nonprofit.patterns.observer.interfaces.DomainEvent;

/**
 * PATTERN: Observer | ROLE: concrete notifications (immutable records) published on the EventBus.
 * Each record has a short constructor that stamps the current time.
 */
public final class Events {

    private Events() {
    }

    /** A record was created, updated or deleted through the CRUD or look-up pages. */
    public record RecordChanged(String entity, long recordId, String change, String label,
                                LocalDateTime occurredAt) implements DomainEvent {
        public RecordChanged(String entity, long recordId, String change, String label) {
            this(entity, recordId, change, label, LocalDateTime.now());
        }

        public String describe() {
            return entity + " #" + recordId + " '" + label + "' " + change;
        }
    }

    public record DonationReceived(long donationId, long donorId, BigDecimal amount,
                                   LocalDateTime occurredAt) implements DomainEvent {
        public DonationReceived(long donationId, long donorId, BigDecimal amount) {
            this(donationId, donorId, amount, LocalDateTime.now());
        }

        public String describe() {
            return "Donation #" + donationId + " of " + amount + " received from donor #" + donorId;
        }
    }

    public record PledgeRecorded(long donationId, long donorId, BigDecimal amount,
                                 LocalDateTime occurredAt) implements DomainEvent {
        public PledgeRecorded(long donationId, long donorId, BigDecimal amount) {
            this(donationId, donorId, amount, LocalDateTime.now());
        }

        public String describe() {
            return "Pledge #" + donationId + " of " + amount + " recorded for donor #" + donorId;
        }
    }

    /** One changed detail of an event: what changed, from what, to what. */
    public record Change(String field, String before, String after) {
    }

    public record EventUpdated(long eventId, String title, List<Change> changes,
                               LocalDateTime occurredAt) implements DomainEvent {
        public EventUpdated(long eventId, String title, List<Change> changes) {
            this(eventId, title, List.copyOf(changes), LocalDateTime.now());
        }

        public String describe() {
            return "Event #" + eventId + " '" + title + "' changed (" + changes.stream()
                    .map(c -> c.field() + ": " + c.before() + " -> " + c.after())
                    .collect(Collectors.joining(", ")) + ")";
        }
    }

    public record AttendeeRegistered(long eventId, long registrationId,
                                     LocalDateTime occurredAt) implements DomainEvent {
        public AttendeeRegistered(long eventId, long registrationId) {
            this(eventId, registrationId, LocalDateTime.now());
        }

        public String describe() {
            return "Registration #" + registrationId + " for event #" + eventId;
        }
    }

    public record VolunteerAssigned(long assignmentId, long volunteerId, long eventId,
                                    LocalDateTime occurredAt) implements DomainEvent {
        public VolunteerAssigned(long assignmentId, long volunteerId, long eventId) {
            this(assignmentId, volunteerId, eventId, LocalDateTime.now());
        }

        public String describe() {
            return "Volunteer #" + volunteerId + " assigned to event #" + eventId;
        }
    }

    public record HoursLogged(long assignmentId, long volunteerId, BigDecimal hours,
                              LocalDateTime occurredAt) implements DomainEvent {
        public HoursLogged(long assignmentId, long volunteerId, BigDecimal hours) {
            this(assignmentId, volunteerId, hours, LocalDateTime.now());
        }

        public String describe() {
            return hours + " h logged for volunteer #" + volunteerId;
        }
    }

    public record DistributionRecorded(long distributionId, long beneficiaryId, BigDecimal totalValue,
                                       LocalDateTime occurredAt) implements DomainEvent {
        public DistributionRecorded(long distributionId, long beneficiaryId, BigDecimal totalValue) {
            this(distributionId, beneficiaryId, totalValue, LocalDateTime.now());
        }

        public String describe() {
            return "Distribution #" + distributionId + " worth " + totalValue
                    + " to beneficiary #" + beneficiaryId;
        }
    }
}
