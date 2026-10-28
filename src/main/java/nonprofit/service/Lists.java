package nonprofit.service;

/** Tiny helper for comma separated text lists. */
public class Lists {

    public static boolean contains(String commaList, String item) {
        if (commaList == null) {
            return false;
        }
        String[] parts = commaList.split(",");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].trim().equals(item)) {
                return true;
            }
        }
        return false;
    }
}
