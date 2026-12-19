package nonprofit.model.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import nonprofit.core.TextTemplate;
import nonprofit.model.LookupItem;
import nonprofit.model.Message;
import nonprofit.model.Recipient;
import nonprofit.model.repository.DataStore;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.decorator.classes.RenderedMessage;
import nonprofit.patterns.decorator.classes.TextMessage;
import nonprofit.patterns.factory.classes.ChannelFactory;
import nonprofit.patterns.factory.interfaces.Channel;
import nonprofit.patterns.strategy.interfaces.CommunicationStrategy;

/**
 * Communication Module. This class is the Context of the communication Strategy: it asks the
 * strategy for the recipient's kind which channels to use and which decorators to stack, then
 * asks ChannelFactory for each channel object. Every attempt (sent, failed, skipped for lack
 * of consent or because the channel is inactive) is logged in the messages repository.
 */
public class CommunicationService {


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
