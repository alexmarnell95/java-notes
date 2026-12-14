package features.oop.questions.answers;

/**
 * Q7: Overloading vs overriding.
 *
 * OVERLOADING: several methods in the same class with the same name but different parameter lists.
 * OVERRIDING: a subclass provides its own version of an inherited method, with the same signature.
 *
 * Remember:
 * - Overloading is chosen at COMPILE time, using the DECLARED types of the arguments.
 *   Overriding is chosen at RUNTIME, using the ACTUAL type of the object.
 *   So print(shapeVariable) calls print(Shape) even when the object is a Circle, while
 *   shapeVariable.area() still runs Circle's area().
 * - Overloads must differ in their parameter lists. A different return type alone won't compile.
 * - An override must have the same name and parameters. It may return a subtype (a "covariant" return
 *   type), and it may not reduce visibility (public can't become private).
 * - Static methods aren't overridden. A subclass static method with the same signature just HIDES the
 *   parent's, and the declared type decides which one runs.
 */
public final class Q7 {

    static String print(Q5.Shape shape) {
        return "print(Shape) -> " + shape.describe();
    }

    static String print(Q5.Circle circle) {
        return "print(Circle) -> " + circle.describe();
    }

    public static void main(String[] args) {
        Q5.Circle asCircle = new Q5.Circle(1);
        Q5.Shape asShape = asCircle; // the same object, held in a variable of the supertype

        System.out.println(print(asCircle)); // print(Circle): the declared type is Circle
        System.out.println(print(asShape));  // print(Shape): decided at compile time by the declared type Shape

        // Overriding: the actual object is a Circle, so Circle's area() runs whatever the variable's type
        System.out.printf("asShape.area() = %.2f%n", asShape.area());
    }
}
