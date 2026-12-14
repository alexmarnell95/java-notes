package features.oop.examples;

/**
 * Interface: a contract that says what a class can do. A class can implement several interfaces.
 * Interfaces can have default methods (with a body) but no instance fields.
 */
public final class InterfaceExample {

    interface Greeter {
        String greet(String name);                 // abstract: implementers must provide it

        default String greetAll(String... names) { // default: inherited, and can be overridden
            StringBuilder sb = new StringBuilder();
            for (String name : names) {
                sb.append(greet(name)).append('\n');
            }
            return sb.toString();
        }
    }

    interface Named {
        String name();
    }

    static final class EnglishGreeter implements Greeter, Named { // implements two interfaces
        @Override
        public String greet(String name) {         // interface methods are public
            return "Hello, " + name;
        }

        @Override
        public String name() {
            return "English";
        }
    }

    public static void main(String[] args) {
        EnglishGreeter english = new EnglishGreeter();
        Greeter greeter = english;                 // usable as a Greeter...
        Named named = english;                     // ...or as a Named
        System.out.print(greeter.greetAll("Alice", "Bob"));
        System.out.println("Greeter: " + named.name());
    }
}
