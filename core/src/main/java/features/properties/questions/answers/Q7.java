package features.properties.questions.answers;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Q7: ${placeholder} substitution.
 *
 * Find each ${key}, resolve that key (recursively, since its value may contain placeholders too), and
 * substitute it in. A stack of keys currently being resolved detects cycles: if a key is reached again
 * while it's still being resolved, it refers to itself.
 *
 * Remember:
 * - Resolve placeholders AFTER layering (Q6), so ${db.host} uses the final, overridden value. That's
 *   why db.url changes in dev without being redefined.
 * - Always guard against cycles in recursive resolution, or a bad config becomes a StackOverflowError.
 * - Matcher.appendReplacement/appendTail is the standard "find and replace with computed text" loop.
 *   Matcher.quoteReplacement stops $ and \ in values from being treated as special.
 */
public final class Q7 {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}]+)}");

    static String resolve(String key, Properties props, Deque<String> resolving) {
        if (resolving.contains(key)) {
            throw new IllegalStateException("placeholder cycle: " + String.join(" -> ", resolving.reversed()) + " -> " + key);
        }
        String raw = props.getProperty(key);
        if (raw == null) {
            throw new IllegalStateException("unknown placeholder ${" + key + "}"
                    + (resolving.isEmpty() ? "" : " used by '" + resolving.peek() + "'"));
        }
        resolving.push(key);
        Matcher m = PLACEHOLDER.matcher(raw);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(out, Matcher.quoteReplacement(resolve(m.group(1), props, resolving)));
        }
        m.appendTail(out);
        resolving.pop();
        return out.toString();
    }

    static String resolve(String key, Properties props) {
        return resolve(key, props, new ArrayDeque<>());
    }

    public static void main(String[] args) {
        Properties props = new Properties();
        Map<String, Q6.Value> layered = Q6.resolve("dev", Map.of(), new Properties());
        layered.forEach((k, v) -> props.setProperty(k, v.value()));
        System.out.println("db.url = " + resolve("db.url", props)); // uses dev-db.internal

        Properties broken = new Properties();
        broken.setProperty("a", "${b}");
        broken.setProperty("b", "x-${a}");
        broken.setProperty("c", "${nope}");
        for (String key : new String[] {"a", "c"}) {
            try {
                resolve(key, broken);
            } catch (IllegalStateException e) {
                System.out.println("error: " + e.getMessage());
            }
        }
    }
}
