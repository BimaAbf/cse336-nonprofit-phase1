package nonprofit.service;

import java.util.ArrayList;
import java.util.List;

import nonprofit.core.DomainException;
import nonprofit.model.Beneficiary;
import nonprofit.model.Donor;
import nonprofit.model.LookupItem;
import nonprofit.model.MessageLog;
import nonprofit.model.Recipient;
import nonprofit.model.Registration;
import nonprofit.model.Volunteer;
import nonprofit.patterns.decorator.Content;
import nonprofit.patterns.decorator.PlainContent;
import nonprofit.patterns.factory.channel.Channel;
import nonprofit.patterns.factory.channel.ChannelFactory;
import nonprofit.patterns.strategy.communication.CommunicationStrategies;
import nonprofit.patterns.strategy.communication.CommunicationStrategy;
import nonprofit.repository.DataStore;

/** Sends messages to people, respecting consent and channel settings. */
public class CommunicationService {

    private DataStore store;
    private ChannelFactory channels;

    public CommunicationService(DataStore store, ChannelFactory channels) {
        this.store = store;
        this.channels = channels;
    }

    public List<Recipient> recipients(String kind) {
        List<Recipient> result = new ArrayList<Recipient>();
        if (kind.equals("donor")) {
            for (Donor d : store.donors.all()) {
                result.add(Recipient.of(d));
            }
        } else if (kind.equals("volunteer")) {
            for (Volunteer v : store.volunteers.all()) {
                result.add(Recipient.of(v));
            }
        } else if (kind.equals("beneficiary")) {
            for (Beneficiary b : store.beneficiaries.all()) {
                result.add(Recipient.of(b));
            }
        } else if (kind.equals("attendee")) {
            for (Registration r : store.registrations.all()) {
                result.add(Recipient.of(r));
            }
        } else {
            throw new DomainException("Unknown recipient group: " + kind);
        }
        return result;
    }
}
