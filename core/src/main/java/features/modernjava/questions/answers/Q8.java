package features.modernjava.questions.answers;

/**
 * Q8: Record patterns.
 *
 * A record pattern takes a record APART into its components in one step, and patterns can be nested.
 * `Line(Point(var x1, var y1), Point(var x2, var y2))` checks that o is a Line, and pulls out all four
 * numbers.
 *
 * Remember:
 * - Record patterns work in instanceof and in switch: case Point(int x, int y) when x == 0 -> ...
 * - Use `var` for a component's type, or write it explicitly. The order matches the record's components.
 * - Combined with sealed types, they let you write "match on the shape of the data" code that's
 *   checked by the compiler.
 */
public final class Q8 {

    record Point(int x, int y) {
    }

    record Line(Point start, Point end) {
    }

    static double length(Object o) {
        if (o instanceof Line(Point(var x1, var y1), Point(var x2, var y2))) {
            return Math.hypot(x2 - x1, y2 - y1);
        }
        throw new IllegalArgumentException("not a line: " + o);
    }

    static String where(Point p) {
        return switch (p) {
            case Point(int x, int y) when x == 0 && y == 0 -> "origin";
            case Point(int x, int y) when y == 0 -> "on the x-axis at " + x;
            case Point(int x, int y) when x == 0 -> "on the y-axis at " + y;
            case Point(int x, int y) -> "at (" + x + ", " + y + ")";
        };
    }

    public static void main(String[] args) {
        System.out.println(length(new Line(new Point(0, 0), new Point(3, 4)))); // 5.0
        for (Point p : new Point[] {new Point(0, 0), new Point(5, 0), new Point(0, -2), new Point(1, 1)}) {
            System.out.println(where(p));
        }
    }
}
