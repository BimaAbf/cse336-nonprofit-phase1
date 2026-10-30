package nonprofit.service;

import nonprofit.core.Money;
import nonprofit.model.Donor;
import nonprofit.model.Recipient;
import nonprofit.patterns.observer.DomainEvent;
import nonprofit.patterns.observer.Observer;
import nonprofit.repository.DataStore;

/** Sends a thank-you or pledge confirmation to the donor. */
public class ThankYouObserver implements Observer {
    // PATTERN: Observer | ROLE: ConcreteObserver

    private CommunicationService communication;
    private DataStore store;

    public ThankYouObserver(CommunicationService communication, DataStore store) {
        this.communication = communication;
        this.store = store;
    }

    public void update(DomainEvent e) {
        Donor donor = store.donors.get(e.donorId);
        String amount = "";
        if (e.amount != null) {
            amount = Money.format(e.amount);
        }
        String subject = "Thank you for your donation";
        String body = "Dear " + donor.fullName + ", thank you for your donation of " + amount + ".";
        if (e.type.equals(DomainEvent.PLEDGE)) {
            subject = "Pledge confirmation";
            body = "Dear " + donor.fullName + ", we recorded your pledge of " + amount + ".";
        }
        communication.send(Recipient.of(donor), subject, body, false);
    }
}
