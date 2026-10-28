package nonprofit.core;

/** Error for every business rule, validation or not-found problem. */
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
