package features.equalshashcode.questions.answers;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Q3: Writing equals and hashCode.
 *
 * The standard recipe for equals():
 * 1. Same object? Return true (a quick shortcut).
 * 2. Not the right type, or null? Return false. `instanceof` also returns false for null.
 * 3. Cast, then compare every field that matters.
 * hashCode() must use the same fields as equals().
 *
 * Remember:
 * - The signature must be equals(Object o), NOT equals(Point p). equals(Point) would OVERLOAD rather than
 *   override, and HashSet/HashMap would never call it. @Override catches this mistake at compile time.
 * - Use Objects.hash(field1, field2, ...) for hashCode(). (The classic hand-written form is 31 * x + y.)
 * - Compare fields that could be null with Objects.equals(a, b). For double/float, use Double.compare.
 * - Make the class final, or see Q7 for why inheritance makes equals tricky.
 * - Also override toString(): it makes test failures and logs much easier to read.
 */
public final class Q3 {

    static final class Point {
        private final int x;
        private final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Point other)) { // pattern matching: checks the type and casts in one step
                return false;
            }
            return x == other.x && y == other.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "Point(" + x + ", " + y + ")";
        }
    }

    public static void main(String[] args) {
        Point a = new Point(1, 2);
        Point b = new Point(1, 2);
        System.out.println("a.equals(b): " + a.equals(b));                      // true
        System.out.println("same hash:   " + (a.hashCode() == b.hashCode()));  // true

        Set<Point> set = new HashSet<>();
        set.add(a);
        set.add(b);
        System.out.println("set: " + set + ", size " + set.size());           // size 1
        System.out.println("contains(new Point(1, 2)): " + set.contains(new Point(1, 2))); // true
    }
}
