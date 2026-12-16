package features.keywords.questions.answers;

/**
 * Q2: Static methods aren't polymorphic.
 *
 * Instance methods are chosen at RUN time by the object's actual class (OOP Q6): animal.name() on a Dog
 * calls Dog.name().
 * Static methods are chosen at COMPILE time by the variable's declared type: animal.kind() with
 * `Animal animal` calls Animal.kind(), whatever object it holds. Dog.kind() doesn't override
 * Animal.kind(); it HIDES it. @Override on it is a compile error ("method does not override or implement
 * a method from a supertype").
 *
 * Calling a static method through a variable (animal.kind()) compiles, but is misleading, and
 * javac -Xlint warns about it ("static method should be qualified by type name"). Always write
 * Animal.kind() or Dog.kind().
 *
 * So: if behaviour should vary by subclass, it must be an instance method. That's also why static
 * methods are hard to swap out in tests.
 *
 * Remember:
 * - Static methods are resolved by the declared type at compile time: no overriding, only hiding.
 * - Call static methods through the class name, never through a variable.
 * - Behaviour that varies by subclass -> instance method.
 */
public final class Q2 {

    static class Animal {
        static String kind() {
            return "animal";
        }

        String name() {
            return "some animal";
        }
    }

    static final class Dog extends Animal {
        // @Override   <- compile error: static methods can't be overridden
        static String kind() {
            return "dog";
        }

        @Override
        String name() {
            return "Rex";
        }
    }

    public static void main(String[] args) {
        Animal animal = new Dog();
        System.out.println("instance method: " + animal.name());
        System.out.println("static method via Animal: " + Animal.kind() + ", via Dog: " + Dog.kind());
        // instance method: Rex                           <- Dog's version: chosen at run time
        // static method via Animal: animal, via Dog: dog  <- chosen by the type you name
        // (animal.kind() would also print "animal": the variable's type is Animal)
    }
}
