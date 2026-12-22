package features.properties.examples;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Expanding placeholders with a regex, recursively, because a value can contain more placeholders.
 *
 * - Matcher.replaceAll(function) calls your function for each match, and uses what it returns.
 * - Wrap the replacement in Matcher.quoteReplacement: $ and \ are special in replacements.
 * - Track the names being expanded RIGHT NOW. Meeting one again means a cycle, which would recurse for ever.
 *   Remove each name when it's done, so using the same one twice in a row is fine.
 */
public final class PlaceholderExample {

    private static final Pattern NAME = Pattern.compile("<([a-z]+)>");   // group 1 is the name inside < >

    static String expand(String name, Map<String, String> templates) {
        return expand(name, templates, new ArrayDeque<>());
    }

    private static String expand(String name, Map<String, String> templates, Deque<String> inProgress) {
        if (inProgress.contains(name)) {
            throw new IllegalStateException("cycle: " + String.join(" -> ", inProgress) + " -> " + name);
        }
        String text = templates.get(name);
        if (text == null) {
            throw new IllegalStateException("unknown name <" + name + ">");
        }
        inProgress.addLast(name);
        String expanded = NAME.matcher(text)
                .replaceAll(match -> Matcher.quoteReplacement(expand(match.group(1), templates, inProgress)));
        inProgress.removeLast();
        return expanded;
    }

    public static void main(String[] args) {
        Map<String, String> templates = Map.of(
                "email", "<greeting>! Bye, <sender>",
                "greeting", "Hi from <sender>",
                "sender", "Sam",
                "chicken", "<egg>",
                "egg", "<chicken>",
                "broken", "<nobody>");
        System.out.println(expand("email", templates));       // Hi from Sam! Bye, Sam
        for (String bad : List.of("chicken", "broken")) {
            try {
                expand(bad, templates);
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
            }
        }
        // cycle: chicken -> egg -> chicken
        // unknown name <nobody>
    }
}
