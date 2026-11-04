package nonprofit.patterns.decorator;

import java.util.Map;

import nonprofit.core.TextTemplate;

/**
 * PATTERN: Decorator | ROLE: ConcreteDecorator - puts an Arabic version above the English text.
 * Standard topics use a reviewed Arabic template (ArabicPhrasebook). Free text written by staff
 * cannot be machine-translated offline, so it gets an Arabic greeting and is marked "partial".
 */
public class ArabicTranslationDecorator extends MessageDecorator {

    public ArabicTranslationDecorator(Message wrapped) {
        super(wrapped);
    }

    @Override
    protected RenderedMessage decorate(RenderedMessage inner, Map<String, String> metadata) {
        String[] template = ArabicPhrasebook.TEMPLATES.get(topic());
        String subject;
        String body;
        if (template == null) {
            subject = "رسالة من مؤسسة نور";
            body = "مرحباً،\nلديك رسالة جديدة من المؤسسة (النص الإنجليزي بالأسفل).";
            metadata.put("translation", "partial");
        } else {
            subject = TextTemplate.fill(template[0], context());
            body = TextTemplate.fill(template[1], context());
            metadata.put("translation", "full");
        }
        return with(inner, subject + " | " + inner.subject(), body + "\n\n---\n" + inner.body());
    }
}
