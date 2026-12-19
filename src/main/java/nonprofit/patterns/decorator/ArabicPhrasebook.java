package nonprofit.patterns.decorator;

import java.util.Map;

/**
 * Reviewed Arabic subject and body for each standard topic, used by ArabicTranslationDecorator.
 * The placeholders match the English templates in model/service/MessageTemplates.java.
 */
final class ArabicPhrasebook {

    static final Map<String, String[]> TEMPLATES = Map.of(
            "thank_you", new String[] {"شكراً لتبرعك",
                "عزيزنا {name}،\nشكراً جزيلاً على تبرعك بمبلغ {amount}. تبرعك يصنع فرقاً حقيقياً."},
            "ticket_confirmation", new String[] {"تأكيد التسجيل: {event}",
                "مرحباً {name}،\nتم تسجيلك في {event} بتاريخ {date}. رقم التذكرة: {ticket}."},
            "event_update", new String[] {"تحديث على فعالية {event}",
                "مرحباً {name}،\nتم تعديل تفاصيل {event}: {changes}."},
            "assignment", new String[] {"تكليف تطوعي: {event}",
                "مرحباً {name}،\nتم اختيارك للتطوع في {event} يوم {date}. شكراً لعطائك."},
            "event_reminder", new String[] {"تذكير: {event}",
                "مرحباً {name}،\nنذكّرك بأن {event} ستقام يوم {date} في {location}. نتطلع لرؤيتك."},
            "distribution", new String[] {"تأكيد استلام المساعدة",
                "مرحباً {name}،\nنؤكد استلامك {quantity} × {item}. نتمنى لك ولأسرتك كل الخير."});

    private ArabicPhrasebook() {
    }
}
