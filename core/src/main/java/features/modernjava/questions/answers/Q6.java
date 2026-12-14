package features.modernjava.questions.answers;

/**
 * Q6: Sealed classes and interfaces.
 *
 * `sealed ... permits A, B, C` fixes the complete list of subtypes. Nobody else can implement or extend
 * it. That gives you:
 * - a closed set of cases you control, like an enum, but where each case can carry different data
 * - exhaustive switches with no default (Q7): the compiler knows every possible subtype
 *
 * Each permitted subclass must say how it continues the hierarchy:
 * - final       : no further subclasses (records are implicitly final)
 * - sealed      : its own fixed list of subclasses
 * - non-sealed  : open again, so anyone may extend it
 *
 * Remember:
 * - sealed interface + records = an "algebraic data type": a value is EXACTLY ONE of these cases.
 * - If the permitted classes are in the same file, the permits clause can be left out.
 */
public final class Q6 {

    sealed interface Shape permits Circle, Square, Rectangle {
    }

    record Circle(double radius) implements Shape {
    }

    record Square(double side) implements Shape {
    }

    record Rectangle(double width, double height) implements Shape {
    }

    // record Triangle(double base, double height) implements Shape {}  <- compile error: not permitted

    public static void main(String[] args) {
        Shape[] shapes = {new Circle(1), new Square(2), new Rectangle(2, 3)};
        for (Shape shape : shapes) {
            System.out.println(shape);
        }
        System.out.println("permitted: " + Shape.class.getPermittedSubclasses().length + " subclasses");
    }
}
