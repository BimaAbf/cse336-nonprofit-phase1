package nonprofit.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Conversions between form text and typed field values. */
public final class Fields {

    private Fields() {
    }

    public static boolean flag(String value) {
        return "on".equals(value) || "true".equals(value) || "1".equals(value);
    }

    public static int number(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        try {
            int number = Integer.parseInt(value.trim());
            if (number < 0) {
                throw new IllegalArgumentException("'" + value + "' must not be negative");
            }
            return number;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + value + "' is not a whole number");
        }
    }

    public static long id(String value) {
        return value == null || value.isBlank() ? 0 : Long.parseLong(value.trim());
    }

    /** "1,3" -> [1, 3] */
    public static List<Long> ids(String value) {
        List<Long> ids = new ArrayList<>();
        if (value != null) {
            for (String part : value.split(",")) {
                if (!part.isBlank()) {
                    ids.add(Long.parseLong(part.trim()));
                }
            }
        }
        return ids;
    }

    public static String join(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    public static String text(String value) {
        return value == null ? "" : value.trim();
    }
}
