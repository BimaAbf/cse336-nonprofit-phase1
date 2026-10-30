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

    public int sendToGroup(String kind, String subject, String body, boolean urgent) {
        int sent = 0;
        for (Recipient r : recipients(kind)) {
            int before = countSent();
            send(r, subject, body, urgent);
            if (countSent() > before) {
                sent++;
            }
        }
        return sent;
    }

    public void send(Recipient r, String subject, String body, boolean urgent) {
        CommunicationStrategy strategy = CommunicationStrategies.forKind(r.kind);
        List<String> codes = strategy.channels(r, urgent);
        for (int i = 0; i < codes.size(); i++) {
            String code = codes.get(i);
            String problem = problemWith(r, code);
            if (problem != null) {
                log(r, code, "", subject, body, "Skipped: " + problem);
            } else if (deliver(r, code, strategy, subject, body)) {
                return;
            }
        }
    }

    public void postToSocial(String channel, String text) {
        LookupItem row = findChannel(channel);
        if (row == null || !row.active) {
            throw new DomainException("Channel is not available: " + channel);
        }
        Channel c = channels.create(channel);
        c.send(channels.outbox(), channel, "Post", text);
        Recipient everyone = new Recipient();
        everyone.name = "Public";
        log(everyone, channel, channel, "Post", text, "Sent");
    }

    public List<MessageLog> log() {
        return store.messages.all();
    }

    private boolean deliver(Recipient r, String code, CommunicationStrategy strategy, String subject, String body) {
        Channel c = channels.create(code);
        Content text = strategy.decorate(new PlainContent(body), code);
        String address = c.addressOf(r);
        c.send(channels.outbox(), address, subject, text.render());
        log(r, code, address, subject, text.render(), "Sent");
        return true;
    }

    private String problemWith(Recipient r, String code) {
        if (code.equals("email") && !r.consentEmail) {
            return "no email consent";
        }
        if (code.equals("sms") && !r.consentSms) {
            return "no SMS consent";
        }
        LookupItem row = findChannel(code);
        if (row == null || !row.active) {
            return "channel inactive";
        }
        if (!channels.create(code).canReach(r)) {
            return "no address";
        }
        return null;
    }

    private LookupItem findChannel(String code) {
        for (LookupItem i : store.lookups.all()) {
            if (i.table.equals("communication_channels") && i.code.equals(code)) {
                return i;
            }
        }
        return null;
    }

    private int countSent() {
        int n = 0;
        for (MessageLog m : store.messages.all()) {
            if (m.status.equals("Sent")) {
                n++;
            }
        }
        return n;
    }

    private void log(Recipient r, String channel, String address, String subject, String body, String status) {
        MessageLog m = new MessageLog();
        m.recipientName = r.name;
        m.channel = channel;
        m.address = address;
        m.subject = subject;
        m.body = body;
        m.status = status;
        store.messages.add(m);
    }
}
