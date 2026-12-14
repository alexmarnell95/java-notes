package features.equalshashcode.questions.answers;

import java.util.Objects;

/**
 * Q7: equals and inheritance.
 *
 * Point.equals() only checks x and y, so it says a Point equals a ColorPoint at the same position.
 * ColorPoint.equals() requires the other object to be a ColorPoint, so it says the opposite.
 * a.equals(b) is true but b.equals(a) is false: SYMMETRY is broken. Collections then behave differently
 * depending on which object they happen to call equals() on.
 *
 * Fixes:
 * 1. Composition (best): ColoredPoint HAS a Point instead of extending it. Each type has its own simple
 *    equals(), and a ColoredPoint never claims to equal a Point.
 * 2. Use getClass() != o.getClass() instead of instanceof in Point.equals(). Objects of different
 *    classes are then never equal, which restores symmetry. The cost: a subclass that adds no fields at
 *    all still can't equal its parent.
 * 3. Make value classes final (or records), so this situation can't arise.
 *
 * Remember:
 * - You can't extend a class that has its own equals(), add a field that takes part in equality, and
 *   still keep the equals contract. (Effective Java, item 10.) Use composition instead.
 * - That's why Q3's Point is final, and why records can't be extended.
 */
public final class Q7 {

    // Q3's Point, but not final
    static class Point {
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
            if (!(o instanceof Point other)) {
                return false;
            }
            return x == other.x && y == other.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }

    static final class ColorPoint extends Point {
        private final String color;

        ColorPoint(int x, int y, String color) {
            super(x, y);
            this.color = color;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof ColorPoint other)) {
                return false;
            }
            return super.equals(o) && color.equals(other.color);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), color);
        }
    }

    // The fix: composition, reusing Q6's record
    record ColoredPoint(Q6.Point point, String color) {
    }

    public static void main(String[] args) {
        Point point = new Point(1, 2);
        ColorPoint colorPoint = new ColorPoint(1, 2, "red");
        System.out.println("point.equals(colorPoint): " + point.equals(colorPoint)); // true
        System.out.println("colorPoint.equals(point): " + colorPoint.equals(point)); // false: not symmetric!

        Q6.Point plain = new Q6.Point(1, 2);
        ColoredPoint colored = new ColoredPoint(plain, "red");
        System.out.println("plain.equals(colored):    " + plain.equals(colored));  // false
        System.out.println("colored.equals(plain):    " + colored.equals(plain));  // false: symmetric
        System.out.println("same position:            " + colored.point().equals(plain)); // compare positions explicitly
    }
}
