package nonprofit.patterns.adapter;

/** SIMULATED vendor type: either the new post's id or an error message. */
public record GraphResponse(String id, String error) {

    public boolean isSuccess() {
        return error == null;
    }
}
