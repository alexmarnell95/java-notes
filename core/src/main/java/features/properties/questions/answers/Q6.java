package features.properties.questions.answers;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Q6: Layered config.
 *
 * Sources are applied in order of PRECEDENCE: each later layer overrides earlier ones. Defaults live in
 * the app, environment-specific files override them, and the deployment (env vars, -D flags) has the
 * final say without anyone needing to rebuild.
 *
 * Remember:
 * - Typical order, lowest to highest: built-in defaults < config file < env-specific file < environment
 *   variables < system properties / command-line arguments. Spring Boot uses almost exactly this order.
 * - Map env var names to property keys: SERVER_PORT <-> server.port (upper-case, and . becomes _).
 * - Logging which source each value came from saves a lot of debugging when an override "doesn't work".
 */
public final class Q6 {

    record Value(String value, String source) {
    }

    static Map<String, Value> resolve(String env, Map<String, String> environment, Properties systemProps) {
        Map<String, Value> result = new LinkedHashMap<>();
        apply(result, Q2.loadFromClasspath("/features/properties/app.properties"), "app.properties");
        apply(result, Q2.loadFromClasspath("/features/properties/app-" + env + ".properties"), "app-" + env + ".properties");

        for (String key : result.keySet()) {
            String envName = key.toUpperCase().replace('.', '_');
            if (environment.containsKey(envName)) {
                result.put(key, new Value(environment.get(envName), "env " + envName));
            }
            if (systemProps.getProperty(key) != null) {
                result.put(key, new Value(systemProps.getProperty(key), "-D" + key));
            }
        }
        return result;
    }

    private static void apply(Map<String, Value> target, Properties layer, String source) {
        for (String key : layer.stringPropertyNames()) {
            target.put(key, new Value(layer.getProperty(key), source));
        }
    }

    public static void main(String[] args) {
        // Simulated environment and -D flags, so the output doesn't depend on your machine
        Map<String, String> environment = Map.of("SERVER_PORT", "7000");
        Properties systemProps = new Properties();
        systemProps.setProperty("feature.search.enabled", "false");

        resolve("dev", environment, systemProps).forEach((key, v) ->
                System.out.printf("%-24s = %-40s (from %s)%n", key, v.value(), v.source()));
    }
}
