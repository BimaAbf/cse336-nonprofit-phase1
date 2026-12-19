package nonprofit.core;

/** The signed-in user's role does not allow this action (HTTP 403). */
public class AccessDeniedException extends DomainException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
