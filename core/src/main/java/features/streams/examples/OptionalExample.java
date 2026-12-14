package features.streams.examples;

import java.util.Optional;

/**
 * Optional: a value that may be missing. Unwrap it safely instead of calling get().
 */
public final class OptionalExample {

    static Optional<String> findUser(int id) {
        return id == 1 ? Optional.of("alice") : Optional.empty();
    }

    public static void main(String[] args) {
        System.out.println(findUser(1).orElse("guest"));               // alice
        System.out.println(findUser(2).orElse("guest"));               // guest
        System.out.println(findUser(1).map(String::toUpperCase));      // Optional[ALICE]
        findUser(1).ifPresent(name -> System.out.println("hi " + name));
        findUser(2).ifPresentOrElse(
                name -> System.out.println("hi " + name),
                () -> System.out.println("no user"));
        try {
            findUser(2).orElseThrow(() -> new IllegalArgumentException("user 2 not found"));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
