package features.oop.questions.answers;

import java.util.List;

/**
 * Q6: Polymorphism.
 *
 * totalArea() and largest() only know about Shape. Calling s.area() runs the right formula for whichever
 * object s really is, so adding Triangle needed no changes to them.
 *
 * Remember:
 * - The VARIABLE's declared type (Shape) decides which methods you're ALLOWED to call.
 *   The OBJECT's actual type (Triangle) decides which implementation RUNS.
 *   This runtime choice is called "dynamic dispatch".
 * - Code written against a supertype keeps working with subtypes written later. This is the
 *   open/closed principle: open for extension, closed for modification.
 * - If you find yourself writing `if (s instanceof Circle) ... else if (s instanceof Rectangle) ...` to
 *   choose behaviour, that's usually a sign the behaviour should be a method on the type instead.
 */
public final class Q6 {

    // A new shape, added without touching Q5's classes or the methods below.
    static final class Triangle extends Q5.Shape {
        private final double side; // equilateral

        Triangle(double side) {
            super("Triangle");
            this.side = side;
        }

        @Override
        double area() {
            return Math.sqrt(3) / 4 * side * side;
        }

        @Override
        double perimeter() {
            return 3 * side;
        }
    }

    static double totalArea(List<Q5.Shape> shapes) {
        double total = 0;
        for (Q5.Shape shape : shapes) {
            total += shape.area(); // each shape's own area() runs
        }
        return total;
    }

    static Q5.Shape largest(List<Q5.Shape> shapes) {
        if (shapes.isEmpty()) {
            throw new IllegalArgumentException("no shapes");
        }
        Q5.Shape largest = shapes.get(0);
        for (Q5.Shape shape : shapes) {
            if (shape.area() > largest.area()) {
                largest = shape;
            }
        }
        return largest;
    }

    public static void main(String[] args) {
        List<Q5.Shape> shapes = List.of(new Q5.Circle(1), new Q5.Rectangle(2, 3), new Triangle(4));
        for (Q5.Shape shape : shapes) {
            System.out.println(shape.describe());
        }
        System.out.printf("Total area: %.2f%n", totalArea(shapes));
        System.out.println("Largest: " + largest(shapes).name()); // Triangle (6.93)
    }
}
