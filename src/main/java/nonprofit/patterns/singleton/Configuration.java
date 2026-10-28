package nonprofit.patterns.singleton;

import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Properties;

/** Reads config/settings.properties once. */
// PATTERN: Singleton | ROLE: Singleton (double-checked locking)
public class Configuration {
    private static volatile Configuration instance;
    private Properties props = new Properties();

    private Configuration() {
        try {
            Reader in = new InputStreamReader(new FileInputStream("config/settings.properties"), "UTF-8");
            props.load(in);
            in.close();
        } catch (Exception ex) {
            System.out.println("No settings file, using defaults");
        }
    }

    public static Configuration getInstance() {
        if (instance == null) {
            synchronized (Configuration.class) {
                if (instance == null) {
                    instance = new Configuration();
                }
            }
        }
        return instance;
    }

    public String get(String key, String fallback) {
        return props.getProperty(key, fallback);
    }
}
