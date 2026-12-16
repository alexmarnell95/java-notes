package features.keywords.examples;

/**
 * Keywords inside an interface:
 * - plain methods are implicitly public abstract: implementations must provide them.
 * - default (Java 8): a method WITH a body that implementations inherit, and may override. Use it to ADD
 *   a method to an interface without breaking every existing implementation (how List.sort and
 *   Collection.stream were added), or for convenience methods built on the abstract ones.
 * - static (Java 8): a helper or factory that belongs to the interface itself, called as
 *   Shape.square(2). Not inherited by implementations.
 * - private (Java 9): a helper shared by the default methods, hidden from everyone else.
 * - fields are implicitly public static final: constants only. An interface has no instance state.
 *
 * If a class inherits the same default method from two interfaces, it must override it, and can pick one
 * with A.super.method().
 */
public final class InterfaceKeywordsExample {

    interface Shape {
        double UNIT = 1.0;                             // implicitly public static final

        double area();                                 // implicitly public abstract

        default String describe() {                    // inherited, can be overridden
            return name() + " with area " + format(area());
        }

        default String name() {
            return getClass().getSimpleName();
        }

        static Shape square(double side) {             // Shape.square(2)
            return () -> side * side;
        }

        private String format(double value) {          // only for the default methods above
            return String.format("%.2f", value);
        }
    }

    record Circle(double radius) implements Shape {
        public double area() {
            return Math.PI * radius * radius;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Circle(Shape.UNIT).describe());
        System.out.println("square area: " + Shape.square(2).area());
        // Circle with area 3.14
        // square area: 4.0
    }
}
