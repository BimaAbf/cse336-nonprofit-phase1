package nonprofit.patterns.adapter;

/** SIMULATED vendor type: the error XApiClient throws, with an HTTP-like status. */
public class XApiException extends RuntimeException {

    private final int status;

    public XApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
