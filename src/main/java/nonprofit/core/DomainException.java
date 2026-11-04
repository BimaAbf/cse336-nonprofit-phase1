package nonprofit.core;

/** A business rule was violated; controllers show the message to the user as a warning. */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }
}
