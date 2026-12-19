package nonprofit.patterns.singleton.classes;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * PATTERN: Singleton | ROLE: Configuration = Singleton
 * WHY: the organisation has exactly one set of settings (name, currency, which class each
 *      factory builds). Every part of the system must read the same values, also when the web
 *      server handles requests on several threads. The factories read their mapping from here,
 *      which is what makes them configuration-driven.
 *
 * Thread safety: lazy creation with double-checked locking. The field is volatile so a second
 * thread can never see a half-constructed object.
 */
public final class Configuration {

    private static final Path SETTINGS_FILE =
            Path.of(System.getProperty("nonprofit.config", "config/settings.properties"));

    private static volatile Configuration instance;

    private final Properties values = new Properties();

    private Configuration() {
        reload();
    }

    public static Configuration getInstance() {
        Configuration local = instance;
        if (local == null) {
            synchronized (Configuration.class) {
                local = instance;
                if (local == null) {
                    local = new Configuration();
                    instance = local;
                }
            }
        }
        return local;
    }

    /** Re-read settings.properties, discarding run-time overrides (used at start-up and by tests). */
    public synchronized void reload() {
        values.clear();
        try (Reader reader = Files.newBufferedReader(SETTINGS_FILE, StandardCharsets.UTF_8)) {
            values.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + SETTINGS_FILE.toAbsolutePath(), e);
        }
    }

    public String get(String key) {
        return values.getProperty(key, "");
    }

    public String get(String key, String defaultValue) {
        return values.getProperty(key, defaultValue);
    }

    /** Override one value at run time (e.g. the data folder used by tests). */
    public void set(String key, String value) {
        values.setProperty(key, value);
    }

    /** All keys starting with prefix, without the prefix: "factory.channel." -> {email=EmailChannel}. */
    public Map<String, String> withPrefix(String prefix) {
        Map<String, String> result = new TreeMap<>();
        for (String key : values.stringPropertyNames()) {
            if (key.startsWith(prefix)) {
                result.put(key.substring(prefix.length()), values.getProperty(key));
            }
        }
        return result;
    }

    public String currency() {
        return get("currency", "EGP");
    }

    public Path dataDir() {
        return Path.of(get("data.dir", "data"));
    }
}
