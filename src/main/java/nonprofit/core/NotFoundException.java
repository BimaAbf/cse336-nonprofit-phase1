package nonprofit.core;

/** The requested record or page does not exist (shown as HTTP 404). */
public class NotFoundException extends DomainException {

    public NotFoundException(String message) {
        super(message);
    }
}
