package nonprofit.model.repository;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import nonprofit.core.NotFoundException;

/** The six look-up tables managed from the admin pages, with their own extra column. */
public enum LookupTable {

    DONATION_TYPES("donation_types", "Donation types",
            "What the gift is for; the tax rule picks the deduction Strategy used on receipts.",
            "Tax rule", choices("full", "Fully deductible", "in_kind", "In-kind (appraised value)",
                                "benefit", "Minus benefit received")),
    PAYMENT_METHODS("payment_methods", "Payment methods",
            "How the gift arrives; the processor picks the class built by DonationMethodFactory.",
            "Processor", choices("online", "Online payment", "cheque", "Cheque",
                                 "offline", "Cash / bank transfer", "in_kind", "In-kind goods",
                                 "pledge", "Pledge (promise to pay)")),
    SKILLS("skills", "Volunteer skills", "Used to match volunteers to events.", "", Map.of()),
    EVENT_TYPES("event_types", "Event types", "Fundraiser, workshop, outreach...", "", Map.of()),
    NEED_CATEGORIES("need_categories", "Need categories", "Main need of a beneficiary household.",
            "", Map.of()),
    COMMUNICATION_CHANNELS("communication_channels", "Communication channels",
            "Inactive channels are skipped; the code picks the class built by ChannelFactory.",
            "Kind", choices("direct", "Direct message", "social", "Social media post"));

    private final String key;
    private final String title;
    private final String purpose;
    private final String extraLabel;
    private final Map<String, String> extraChoices;

    LookupTable(String key, String title, String purpose, String extraLabel,
                Map<String, String> extraChoices) {
        this.key = key;
        this.title = title;
        this.purpose = purpose;
        this.extraLabel = extraLabel;
        this.extraChoices = extraChoices;
    }

    public String key() { return key; }
    public String title() { return title; }
    public String purpose() { return purpose; }
    public String extraLabel() { return extraLabel; }
    public Map<String, String> extraChoices() { return extraChoices; }
    public boolean hasExtra() { return !extraLabel.isEmpty(); }

    public static LookupTable byKey(String key) {
        return Arrays.stream(values()).filter(t -> t.key.equals(key)).findFirst()
                .orElseThrow(() -> new NotFoundException("Unknown look-up table '" + key + "'"));
    }

    private static Map<String, String> choices(String... pairs) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        return map;
    }
}
