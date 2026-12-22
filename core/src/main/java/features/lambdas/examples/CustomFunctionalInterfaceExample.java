package features.lambdas.examples;

import java.util.List;

/**
 * Your own functional interface: one abstract method, marked @FunctionalInterface. The annotation is
 * optional, but makes the compiler reject a second abstract method ("multiple non-overriding abstract
 * methods found"), which would break every lambda. Default and static methods are allowed.
 */
public final class CustomFunctionalInterfaceExample {

    @FunctionalInterface
    interface Validator {
        boolean isValid(String input);              // the single abstract method

        default Validator and(Validator other) {    // returns a new Validator that combines both
            return input -> isValid(input) && other.isValid(input);
        }
    }

    /** A method that takes behaviour as a parameter. */
    static long countValid(Validator validator, List<String> inputs) {
        long count = 0;
        for (String input : inputs) {
            if (validator.isValid(input)) {         // call it like any other method
                count++;
            }
        }
        return count;
    }

    public static void main(String[] args) {
        Validator notBlank = s -> !s.isBlank();
        Validator shortEnough = s -> s.length() <= 10;
        Validator username = notBlank.and(shortEnough);

        System.out.println(username.isValid("alice"));            // true
        System.out.println(username.isValid("   "));              // false
        System.out.println(username.isValid("averyveryverylongname")); // false
        System.out.println(countValid(notBlank, List.of("a", " ", "b")));  // 2
        System.out.println(countValid(s -> s.startsWith("x"), List.of("xy", "z"))); // 1: a lambda passed directly
    }
}
