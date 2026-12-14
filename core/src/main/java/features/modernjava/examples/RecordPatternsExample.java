package features.modernjava.examples;

/**
 * Record patterns: take records apart (even nested ones) inside instanceof and switch.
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
            case Point(var x, _) -> "point with x = " + x;   // _ = don't care
            default -> "unknown";
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(new Circle(new Point(1, 2), 5)));
        System.out.println(describe(new Circle(new Point(0, 0), 0)));
        System.out.println(describe(new Point(9, 9)));
    }
}
