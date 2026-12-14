package features.equalshashcode.questions.answers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Q8: Comparable.
 *
 * Comparable gives a class its NATURAL ORDER: the order Collections.sort(), List.sort(null) and TreeSet
 * use by default. compareTo() compares field by field, most important first, and moves on only when
 * they're equal.
 *
 * Sorting the versions as strings goes wrong because strings compare character by character:
 * "1.10.0" comes before "1.2.0" because '1' < '2'. As numbers, 10 > 2.
 *
 * Remember:
 * - a.compareTo(b) returns NEGATIVE if a comes first, ZERO if they're the same, POSITIVE if a comes
 *   after. Only the sign matters, not the size.
 * - Use Integer.compare(a, b), not a - b. Subtraction can overflow: Integer.MIN_VALUE - 1 wraps around
 *   to a large positive number, which gives the wrong sign.
 * - Keep compareTo CONSISTENT WITH EQUALS: compareTo() == 0 exactly when equals() is true.
 *   TreeSet and TreeMap use compareTo() instead of equals(), so if the two disagree, a HashSet and a
 *   TreeSet can disagree about the same data. BigDecimal is the classic example (see main).
 */
public final class Q8 {

    record Version(int major, int minor, int patch) implements Comparable<Version> {

        static Version parse(String text) {
            String[] parts = text.split("\\."); // split() takes a regex, and "." means "any character"
            if (parts.length != 3) {
                throw new IllegalArgumentException("expected major.minor.patch, got " + text);
            }
            return new Version(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        }

        @Override
        public int compareTo(Version other) {
            int result = Integer.compare(major, other.major);
            if (result != 0) {
                return result;
            }
            result = Integer.compare(minor, other.minor);
            if (result != 0) {
                return result;
            }
            return Integer.compare(patch, other.patch);
        }

        @Override
        public String toString() {
            return major + "." + minor + "." + patch;
        }
    }

    public static void main(String[] args) {
        List<String> texts = List.of("1.10.0", "1.2.0", "1.2.10", "1.2.9");

        List<Version> versions = new ArrayList<>();
        for (String text : texts) {
            versions.add(Version.parse(text));
        }
        Collections.sort(versions); // uses compareTo()
        System.out.println("as versions: " + versions); // [1.2.0, 1.2.9, 1.2.10, 1.10.0]

        List<String> asStrings = new ArrayList<>(texts);
        Collections.sort(asStrings);
        System.out.println("as strings:  " + asStrings); // [1.10.0, 1.2.0, 1.2.10, 1.2.9]: wrong

        // When compareTo and equals disagree: 1.0 and 1.00 compare as equal, but equals() says they're not
        BigDecimal one = new BigDecimal("1.0");
        BigDecimal oneAgain = new BigDecimal("1.00");
        System.out.println("BigDecimal equals: " + one.equals(oneAgain) + ", compareTo: " + one.compareTo(oneAgain));
        System.out.println("HashSet size: " + new HashSet<>(Set.of(one, oneAgain)).size()); // 2 (uses equals)
        System.out.println("TreeSet size: " + new TreeSet<>(Set.of(one, oneAgain)).size()); // 1 (uses compareTo)
    }
}
