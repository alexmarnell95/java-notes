package features.equalshashcode.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * == asks "are these the same object?". equals() asks "do these mean the same thing?".
 *
 * A class that doesn't override equals() inherits Object's version, which just uses ==.
 * For primitives (int, double, ...) == compares values, and is the right choice.
 */
public final class IdentityVsEqualsExample {

    /** No equals(): two equal-looking cats are different. */
    static final class Cat {
        private final String name;

        Cat(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "Cat(" + name + ")";
        }
    }

    public static void main(String[] args) {
        List<Integer> a = new ArrayList<>(List.of(1, 2));
        List<Integer> b = new ArrayList<>(List.of(1, 2));
        System.out.println(a == b);                        // false: two objects
        System.out.println(a.equals(b));                   // true: ArrayList overrides equals

        Cat tom = new Cat("Tom");
        Cat otherTom = new Cat("Tom");
        Cat sameTom = tom;                                 // a second reference to the same object
        System.out.println(tom + " " + otherTom);          // Cat(Tom) Cat(Tom)
        System.out.println(tom.equals(otherTom));          // false: Object.equals is just ==
        System.out.println(tom.equals(sameTom));           // true

        String literal = "hi";
        System.out.println(literal == "hi");               // true, but only because identical literals share one object
        System.out.println(literal.equals(new String("hi"))); // true: always compare Strings with equals
    }
}
