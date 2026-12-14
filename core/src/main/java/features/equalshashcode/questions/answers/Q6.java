package features.equalshashcode.questions.answers;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Q6: Records.
 *
 * `record Point(int x, int y) {}` is one line, and gives you, for free:
 * - private final fields x and y, a constructor, and accessors x() and y() (not getX())
 * - equals() and hashCode() using ALL the components
 * - toString(): "Point[x=1, y=2]"
 *
 * Why records make good HashMap keys: they're immutable (final fields, no setters), so their hash can't
 * change while they're in a map (Q5), and equals/hashCode are always generated correctly and consistently.
 *
 * Remember:
 * - A record's equals() compares ALL its components. If you want equality based on just some of the
 *   fields, a normal class is usually clearer (see Q10).
 * - Records are only SHALLOWLY immutable. A record holding a List can still have that list changed.
 *   Copy it in the constructor, e.g. this.items = List.copyOf(items).
 * - You can add validation in a "compact constructor": record Point(int x, int y) { Point { if (x < 0) throw ...; } }
 */
public final class Q6 {

    record Point(int x, int y) {
    }

    public static void main(String[] args) {
        Point a = new Point(1, 2);
        Point b = new Point(1, 2);
        System.out.println(a + " equals " + b + ": " + a.equals(b)); // true

        Set<Point> set = new HashSet<>(Set.of(a));
        System.out.println("contains(new Point(1, 2)): " + set.contains(new Point(1, 2))); // true

        Map<Point, String> labels = new HashMap<>();
        labels.put(new Point(0, 0), "origin");
        System.out.println("label of (0, 0): " + labels.get(new Point(0, 0))); // origin
    }
}
