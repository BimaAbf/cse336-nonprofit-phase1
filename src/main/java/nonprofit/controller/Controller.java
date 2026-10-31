package nonprofit.controller;

/** Handles the requests of one module. */
public interface Controller {
    Response handle(Request r);
}
