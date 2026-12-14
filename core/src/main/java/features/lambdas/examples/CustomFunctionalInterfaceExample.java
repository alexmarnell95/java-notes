package features.lambdas.examples;

/**
 * Your own functional interface: one abstract method, marked @FunctionalInterface.
 */
public final class CustomFunctionalInterfaceExample {

    @FunctionalInterface
    interface Validator {
        boolean isValid(String input);              // the single abstract method

        default Validator and(Validator other) {    // default methods are allowed
            return input -> isValid(input) && other.isValid(input);
        }
    }

    public static void main(String[] args) {
        Validator notBlank = s -> !s.isBlank();
        Validator shortEnough = s -> s.length() <= 10;
        Validator username = notBlank.and(shortEnough);

        System.out.println(username.isValid("alice"));            // true
        System.out.println(username.isValid("   "));              // false
        System.out.println(username.isValid("averyveryverylongname")); // false
    }
}
