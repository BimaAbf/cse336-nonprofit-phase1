package nonprofit.controller;

import nonprofit.patterns.facade.interfaces.NonProfitFacade;

/**
 * Where a controller gets the NonProfitFacade for the request it is handling. Controllers know
 * nothing else about the system: no services, no data store.
 */
@FunctionalInterface
public interface FacadeSource {

    NonProfitFacade forRequest(Request request);
}
