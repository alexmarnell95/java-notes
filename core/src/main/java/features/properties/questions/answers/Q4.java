package features.properties.questions.answers;

import java.time.Duration;
import java.util.Properties;

/**
 * Q4: Typed, validated config.
 *
 * Parse and validate EVERYTHING once at startup. A typo in a config file should stop the app straight
 * away with a clear message, not cause a NumberFormatException an hour later in the middle of a request.
 *
 * Remember:
 * - FAIL FAST on config: read and validate it all at startup, and put the key and the bad value in the
 *   error message.
 * - Wrap raw Properties in a typed class (or record), so the rest of the code never handles strings.
 * - Boolean.parseBoolean("yes") returns false without complaining. Validate booleans strictly.
 * - Spring Boot's @ConfigurationProperties does all this for you (see libraries/spring).
 */
public final class Q4 {

    static final class AppConfig {
        private final Properties props;

        AppConfig(Properties props) {
            this.props = props;
        }

        String requireString(String key) {
            String value = props.getProperty(key);
            if (value == null || value.isBlank()) {
                throw new IllegalStateException("missing required config '" + key + "'");
            }
            return value.trim();
        }

        int getInt(String key, int defaultValue) {
            String value = props.getProperty(key);
            if (value == null) {
                return defaultValue;
            }
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                throw new IllegalStateException("config '" + key + "' must be an integer, was '" + value + "'", e);
            }
        }

        boolean getBoolean(String key, boolean defaultValue) {
            String value = props.getProperty(key);
            if (value == null) {
                return defaultValue;
            }
            return switch (value.trim().toLowerCase()) {
                case "true" -> true;
                case "false" -> false;
                default -> throw new IllegalStateException("config '" + key + "' must be true or false, was '" + value + "'");
            };
        }

        Duration getDuration(String key) {
            String value = requireString(key);
            try {
                if (value.endsWith("ms")) {
                    return Duration.ofMillis(Long.parseLong(value.substring(0, value.length() - 2)));
                }
                long amount = Long.parseLong(value.substring(0, value.length() - 1));
                return switch (value.charAt(value.length() - 1)) {
                    case 's' -> Duration.ofSeconds(amount);
                    case 'm' -> Duration.ofMinutes(amount);
                    case 'h' -> Duration.ofHours(amount);
                    default -> throw new IllegalStateException("unknown unit");
                };
            } catch (RuntimeException e) {
                throw new IllegalStateException("config '" + key + "' must be a duration like 500ms, 30s, 2m or 1h, was '" + value + "'", e);
            }
        }
    }

    public static void main(String[] args) {
        AppConfig config = new AppConfig(Q2.loadFromClasspath("/features/properties/app.properties"));
        System.out.println("name:    " + config.requireString("app.name"));
        System.out.println("port:    " + config.getInt("server.port", 80));
        System.out.println("threads: " + config.getInt("server.threads", 8) + " (default)");
        System.out.println("search:  " + config.getBoolean("feature.search.enabled", false));
        System.out.println("timeout: " + config.getDuration("server.timeout"));

        Properties bad = new Properties();
        bad.setProperty("server.port", "eighty");
        bad.setProperty("server.timeout", "30 seconds");
        AppConfig badConfig = new AppConfig(bad);
        for (Runnable check : new Runnable[] {
                () -> badConfig.getInt("server.port", 80),
                () -> badConfig.getDuration("server.timeout"),
                () -> badConfig.requireString("app.name")}) {
            try {
                check.run();
            } catch (IllegalStateException e) {
                System.out.println("error:   " + e.getMessage());
            }
        }
    }
}
