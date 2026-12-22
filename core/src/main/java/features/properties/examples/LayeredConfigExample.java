package features.properties.examples;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Layered config: start with defaults, then let more specific sources override them. Put each layer into the
 * same Map in order, and later puts win. A common order, weakest first:
 *   defaults file -> environment-specific file -> environment variables -> -D system properties
 *
 * Remembering where each value came from makes "why is it using THAT value?" easy to answer. Pass the
 * environment in as a parameter, and it's easy to test.
 */
public final class LayeredConfigExample {

    record Setting(String value, String from) {
    }

    static void apply(Map<String, Setting> settings, Map<String, String> layer, String from) {
        layer.forEach((key, value) -> settings.put(key, new Setting(value, from))); // replaces an earlier value
    }

    /** log.level -> LOG_LEVEL, because environment variable names can't contain dots. */
    static String envName(String key) {
        return key.toUpperCase(Locale.ROOT).replace('.', '_');
    }

    static Map<String, Setting> resolve(Map<String, String> defaults, Map<String, String> testFile,
                                        Map<String, String> environment, Properties systemProps) {
        Map<String, Setting> settings = new TreeMap<>();
        apply(settings, defaults, "defaults");
        apply(settings, testFile, "test file");
        for (String key : List.copyOf(settings.keySet())) {          // a copy: we're changing the map as we go
            String fromEnv = environment.get(envName(key));          // look up only the keys we know about
            if (fromEnv != null) {
                settings.put(key, new Setting(fromEnv, "env " + envName(key)));
            }
            String fromSystem = systemProps.getProperty(key);        // last, so it beats everything
            if (fromSystem != null) {
                settings.put(key, new Setting(fromSystem, "-D" + key));
            }
        }
        return settings;
    }

    public static void main(String[] args) {
        Properties system = new Properties();
        system.setProperty("cache.size", "999");
        Map<String, Setting> settings = resolve(
                Map.of("log.level", "INFO", "cache.size", "10", "theme", "light", "lang", "en"),
                Map.of("theme", "dark"),
                Map.of("LOG_LEVEL", "DEBUG", "CACHE_SIZE", "50"),
                system);
        settings.forEach((key, s) -> System.out.println(key + " = " + s.value() + " (" + s.from() + ")"));
        // cache.size = 999 (-Dcache.size)
        // lang = en (defaults)
        // log.level = DEBUG (env LOG_LEVEL)
        // theme = dark (test file)
    }
}
