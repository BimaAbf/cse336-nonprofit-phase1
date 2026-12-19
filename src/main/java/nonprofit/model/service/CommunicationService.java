package nonprofit.model.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import nonprofit.core.DomainException;
import nonprofit.core.TextTemplate;
import nonprofit.model.Event;
import nonprofit.model.LookupItem;
import nonprofit.model.Message;
import nonprofit.model.Recipient;
import nonprofit.model.repository.DataStore;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.decorator.RenderedMessage;
import nonprofit.patterns.decorator.TextMessage;
import nonprofit.patterns.factory.channel.Channel;
import nonprofit.patterns.factory.channel.ChannelFactory;
import nonprofit.patterns.singleton.Configuration;
import nonprofit.patterns.strategy.communication.CommunicationStrategy;

/**
 * Communication Module. This class is the Context of the communication Strategy: it asks the
 * strategy for the recipient's kind which channels to use and which decorators to stack, then
 * asks ChannelFactory for each channel object. Every attempt (sent, failed, skipped for lack
 * of consent or because the channel is inactive) is logged in the messages repository.
 */
public class CommunicationService {

    public static final String SOCIAL_PAGE = "@NourFoundation";

    private final DataStore store;
    private final ChannelFactory channels;
    private final Map<String, CommunicationStrategy> strategies;

    public CommunicationService(DataStore store, ChannelFactory channels,
                                Map<String, CommunicationStrategy> strategies) {
        this.store = store;
        this.channels = channels;
        this.strategies = strategies;
    }

    /** Send one of the standard messages (see MessageTemplates) filled with the context values. */
    public List<Message> sendTemplate(Recipient recipient, String topic, boolean urgent,
                                      Map<String, String> context) {
        String[] template = MessageTemplates.TEMPLATES.get(topic);
        return send(recipient, topic, TextTemplate.fill(template[0], context),
                TextTemplate.fill(template[1], context), urgent, context);
    }

    public List<Message> send(Recipient recipient, String topic, String subject, String body,
                              boolean urgent, Map<String, String> context) {
        CommunicationStrategy strategy = strategies.get(recipient.kind());
        List<String> codes = strategy.selectChannels(recipient, urgent);
        List<Message> log = new ArrayList<>();
        if (codes.isEmpty()) {
            log.add(record(new Message(recipient, "-", topic, subject, body, "no_consent", "")));
        }
        for (String code : codes) {
            if (!isActive(code)) {
                log.add(record(new Message(recipient, code, topic, subject, body, "channel_inactive", "")));
                continue;
            }
            RenderedMessage rendered = strategy
                    .decorate(new TextMessage(topic, subject, body, context), recipient, code).render();
            Channel.DeliveryResult result = channels.create(code)
                    .send(recipient.addressFor(code), rendered.subject(), rendered.body());
            log.add(record(new Message(recipient, code, topic, rendered.subject(), rendered.body(),
                    result.ok() ? "sent" : "failed: " + result.detail(), rendered.meta("tracking_id"))));
        }
        return log;
    }

    /**
     * Remind everyone registered for an upcoming event, and its volunteers. Returns the messages
     * logged (sent or skipped). Messages cannot be recalled, so this action has no undo.
     */
    public List<Message> sendEventReminder(long eventId) {
        Event event = store.events().get(eventId);
        if (!event.state().isUpcoming()) {
            throw new DomainException("Reminders are only sent for upcoming events; this one is '"
                    + event.state().label() + "'.");
        }
        List<Recipient> recipients = new ArrayList<>();
        store.registrations().where(r -> r.getEventId() == eventId).forEach(r -> recipients.add(Recipient.of(r)));
        store.assignments().where(a -> a.getEventId() == eventId)
                .forEach(a -> recipients.add(Recipient.of(store.volunteers().get(a.getVolunteerId()))));
        List<Message> log = new ArrayList<>();
        for (Recipient recipient : recipients) {
            log.addAll(sendTemplate(recipient, "event_reminder", false, Map.of("name", recipient.name(),
                    "event", event.getTitle(), "date", event.startText(), "location", event.getLocation())));
        }
        return log;
    }

    /** Publish one public post on each selected social channel that is active. */
    public List<Message> postSocial(List<String> platforms, String text) {
        String org = Configuration.getInstance().get("organisation.name");
        Recipient page = new Recipient("public", 0, SOCIAL_PAGE, "", SOCIAL_PAGE, "en",
                new LinkedHashSet<>(platforms), "");
        List<Message> log = new ArrayList<>();
        for (String code : platforms) {
            Optional<LookupItem> row = channelRow(code);
            if (row.isEmpty() || !row.get().isActive() || !"social".equals(row.get().getExtra())) {
                continue;
            }
            Channel.DeliveryResult result = channels.create(code).send(SOCIAL_PAGE, "", text + "\n\n- " + org);
            log.add(record(new Message(page, code, "social_post", "", text,
                    result.ok() ? "sent" : "failed: " + result.detail(), "")));
        }
        return log;
    }

    private Optional<LookupItem> channelRow(String code) {
        return store.lookup(LookupTable.COMMUNICATION_CHANNELS)
                .where(item -> item.getCode().equals(code)).stream().findFirst();
    }

    private boolean isActive(String code) {
        return channelRow(code).map(LookupItem::isActive).orElse(false) && channels.supports(code);
    }

    private Message record(Message message) {
        return store.messages().add(message);
    }
}
