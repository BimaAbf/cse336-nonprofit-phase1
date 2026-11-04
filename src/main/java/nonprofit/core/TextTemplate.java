package nonprofit.core;

import java.util.Map;

/** Replaces {placeholders} in a message template with values from a context map. */
public final class TextTemplate {

    private TextTemplate() {
    }

    public static String fill(String template, Map<String, String> context) {
        String result = template;
        for (Map.Entry<String, String> entry : context.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }
}
