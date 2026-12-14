package features.modernjava.questions.answers;

/**
 * Q7: Pattern matching in switch.
 *
 * Each case matches a TYPE and binds a variable. Because Shape is sealed and every permitted type is
 * covered, the switch is exhaustive and needs no default.
 *
 * If a fourth shape is added to the permits list and not handled here, this switch FAILS TO COMPILE
 * ("the switch expression does not cover all possible input values"). Every place that needs updating
 * is pointed out for you. That's the big win over if/else instanceof chains, or a default case.
 *
 * Remember:
 * - Guards: case Square s when s.side() == 0 -> ...
 *   A guarded case must come BEFORE the unguarded case of the same type, or it's unreachable (compile error).
 * - Cases are checked top to bottom. A more general pattern placed above a more specific one is a
 *   compile error ("dominated").
 * - A switch on an Object only matches null if there's an explicit `case null`. Otherwise it throws a
 *   NullPointerException.
 */
public final class Q7 {

    static double area(Q6.Shape shape) {
        return switch (shape) {
            case Q6.Circle c -> Math.PI * c.radius() * c.radius();
            case Q6.Square s when s.side() == 0 -> {
                System.out.println("  degenerate square");
                yield 0;
            }
            case Q6.Square s -> s.side() * s.side();
            case Q6.Rectangle r -> r.width() * r.height();
        };
    }

    public static void main(String[] args) {
        System.out.printf("%.2f%n", area(new Q6.Circle(1)));
        System.out.printf("%.2f%n", area(new Q6.Square(3)));
        System.out.printf("%.2f%n", area(new Q6.Square(0)));
        System.out.printf("%.2f%n", area(new Q6.Rectangle(2, 5)));
    }
}
