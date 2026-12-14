package features.oop.questions.answers;

/**
 * Q1: The four principles.
 *
 * ENCAPSULATION: keep an object's data private, and only let it change through the object's own methods.
 * The object can then enforce its own rules. (An ATM: you press buttons; you can't reach in and edit
 * your balance.)
 *
 * ABSTRACTION: show WHAT an object does and hide HOW it does it, so callers depend on a simple interface.
 * (A car: you use the steering wheel and pedals without knowing how the engine works.)
 *
 * INHERITANCE: a class can extend another to reuse its code and specialise it. It models an "is-a"
 * relationship: a Dog is an Animal.
 *
 * POLYMORPHISM: "many forms". One type, many implementations: the method that runs depends on the
 * actual object at runtime, not on the type of the variable holding it.
 *
 * Remember:
 * - Encapsulation hides DATA (to protect it). Abstraction hides COMPLEXITY (to make things simpler to
 *   use). They're often confused because both involve "hiding".
 * - Inheritance passes the "is-a" test. If "X is a Y" sounds wrong, don't use extends (see Q9).
 */
public final class Q1 {

    abstract static class Animal {          // ABSTRACTION: callers only need to know an Animal can speak()
        private final String name;          // ENCAPSULATION: private, set once, read through name()

        Animal(String name) {
            this.name = name;
        }

        String name() {
            return name;
        }

        abstract String speak();
    }

    static final class Dog extends Animal { // INHERITANCE: a Dog is an Animal and reuses its name handling
        Dog(String name) {
            super(name);
        }

        @Override
        String speak() {
            return "Woof";
        }
    }

    static final class Cat extends Animal {
        Cat(String name) {
            super(name);
        }

        @Override
        String speak() {
            return "Meow";
        }
    }

    public static void main(String[] args) {
        Animal[] animals = {new Dog("Rex"), new Cat("Tom")};
        for (Animal animal : animals) {
            // POLYMORPHISM: the variable's type is Animal, but each object's own speak() runs
            System.out.println(animal.name() + " says " + animal.speak());
        }
    }
}
