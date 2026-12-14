package features.oop.questions.answers;

/**
 * Q5: Abstraction.
 *
 * Shape says what every shape can do (area, perimeter, describe) without saying how. Each subclass fills
 * in the "how". describe() is written once in Shape and calls area() and perimeter(), which each subclass
 * implements. This is called the "template method" pattern.
 *
 * What you can't do with an abstract class: create it directly. `new Shape(...)` doesn't compile, because
 * a Shape with no area() would make no sense.
 *
 * Remember:
 * - An abstract class can't be instantiated, but it CAN have fields, constructors and normal methods.
 * - A subclass must implement every abstract method, or be declared abstract itself.
 * - A class with even one abstract method must be declared abstract.
 * - Abstraction means callers work with the general type (Shape) and never need to know the formula for
 *   any particular shape.
 */
public final class Q5 {

    abstract static class Shape {
        private final String name;

        protected Shape(String name) { // protected: only subclasses call it
            this.name = name;
        }

        abstract double area();

        abstract double perimeter();

        String describe() {
            return String.format("%s: area %.2f, perimeter %.2f", name, area(), perimeter());
        }

        String name() {
            return name;
        }
    }

    static final class Circle extends Shape {
        private final double radius;

        Circle(double radius) {
            super("Circle");
            this.radius = radius;
        }

        @Override
        double area() {
            return Math.PI * radius * radius;
        }

        @Override
        double perimeter() {
            return 2 * Math.PI * radius;
        }
    }

    static final class Rectangle extends Shape {
        private final double width;
        private final double height;

        Rectangle(double width, double height) {
            super("Rectangle");
            this.width = width;
            this.height = height;
        }

        @Override
        double area() {
            return width * height;
        }

        @Override
        double perimeter() {
            return 2 * (width + height);
        }
    }

    public static void main(String[] args) {
        Shape circle = new Circle(1);
        Shape rectangle = new Rectangle(2, 3);
        System.out.println(circle.describe());    // Circle: area 3.14, perimeter 6.28
        System.out.println(rectangle.describe()); // Rectangle: area 6.00, perimeter 10.00
        // Shape shape = new Shape("?");  <- doesn't compile: Shape is abstract
    }
}
