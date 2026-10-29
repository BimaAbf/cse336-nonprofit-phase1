package nonprofit.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Donation;
import nonprofit.model.LookupItem;
import nonprofit.patterns.factory.donation.DonationMethod;
import nonprofit.patterns.factory.donation.DonationMethodFactory;
import nonprofit.patterns.observer.DomainEvent;
import nonprofit.patterns.observer.EventBus;
import nonprofit.patterns.strategy.tax.TaxStrategies;
import nonprofit.repository.DataStore;

/** Records donations and calculates their tax deduction. */
public class DonationService {

    private DataStore store;
    private DonationMethodFactory factory;
    private LookupService lookups;
    private EventBus bus;

    public DonationService(DataStore store, DonationMethodFactory factory, LookupService lookups, EventBus bus) {
        this.store = store;
        this.factory = factory;
        this.lookups = lookups;
        this.bus = bus;
    }

    public Donation record(Donation d) {
        store.donors.get(d.donorId);
        lookups.byCode("donation_types", d.donationType);
        LookupItem method = lookups.byCode("payment_methods", d.paymentMethod);
        DonationMethod product = factory.create(method.extra);
        product.validate(d);
        d.status = product.initialStatus();
        d.receiptNo = String.format("R-%04d", store.donations.all().size() + 1);
        store.donations.add(d);
        publish(d);
        return d;
    }

    public void markReceived(long donationId) {
        Donation d = store.donations.get(donationId);
        if (!d.status.equals("Pledged")) {
            throw new DomainException("Only a pledged donation can be marked received");
        }
        d.status = "Received";
        store.donations.update(d);
        publish(d);
    }

    public BigDecimal deductible(Donation d) {
        LookupItem type = lookups.byCode("donation_types", d.donationType);
        return TaxStrategies.forRule(type.extra).deductible(d);
    }

    public List<Donation> forDonor(long donorId) {
        List<Donation> result = new ArrayList<Donation>();
        for (Donation d : store.donations.all()) {
            if (d.donorId == donorId) {
                result.add(d);
            }
        }
        return result;
    }

    private void publish(Donation d) {
        String type = DomainEvent.DONATION;
        if (d.status.equals("Pledged")) {
            type = DomainEvent.PLEDGE;
        }
        DomainEvent event = new DomainEvent(type, "Donation " + d.receiptNo + " " + d.status);
        event.donorId = d.donorId;
        event.amount = d.amount;
        bus.publish(event);
    }
}
