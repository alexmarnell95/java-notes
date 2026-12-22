package features.modernjava.examples;

/**
 * Record patterns: take records apart (even nested ones) inside instanceof and switch. The parts become
 * variables, in the order the components were declared.
 */
public final class RecordPatternsExample {

    record Point(int x, int y) {
    }

    record Circle(Point centre, int radius) {
    }

    static String describe(Object o) {
        return switch (o) {
            case Circle(Point(var x, var y), var r) when r == 0 -> "a dot at " + x + "," + y;
            case Circle(Point(var x, var y), var r) -> "circle at " + x + "," + y + " radius " + r;
            case Point(var x, var y) when x == y -> "point on the diagonal at " + x;
            case Point(var x, _) -> "point with x = " + x;   // _ = don't care
            default -> "unknown";
        };
    }

    static int rightEdge(Object o) {
        if (o instanceof Circle(Point(var x, _), var radius)) {  // one step: check, take apart, name the parts
            return x + radius;
        }
        throw new IllegalArgumentException("not a circle: " + o);
    }

    public static void main(String[] args) {
        System.out.println(describe(new Circle(new Point(1, 2), 5))); // circle at 1,2 radius 5
        System.out.println(describe(new Circle(new Point(0, 0), 0))); // a dot at 0,0
        System.out.println(describe(new Point(9, 9)));                // point on the diagonal at 9
        System.out.println(describe(new Point(9, 1)));                // point with x = 9
        System.out.println(rightEdge(new Circle(new Point(1, 2), 5))); // 6
    }
}
