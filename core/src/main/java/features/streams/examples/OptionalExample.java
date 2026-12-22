package features.streams.examples;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Optional: a value that may be missing. Unwrap it safely instead of calling get(), which throws
 * NoSuchElementException when it's empty (so it's no better than a null).
 *
 * orElse(value)      the argument is ALWAYS worked out, even if it isn't needed
 * orElseGet(lambda)  the lambda only runs if the Optional is empty: use it when the default is slow
 */
public final class OptionalExample {

    static Optional<String> findUser(int id) {
        return id == 1 ? Optional.of("alice") : Optional.empty();
    }

    static String slowGuest() {
        System.out.print("(looking up guest) ");
        return "guest";
    }

    public static void main(String[] args) {
        System.out.println(findUser(1).orElse("guest"));               // alice
        System.out.println(findUser(2).orElse("guest"));               // guest
        System.out.println(findUser(1).map(String::toUpperCase));      // Optional[ALICE]

        System.out.println(findUser(1).orElse(slowGuest()));           // (looking up guest) alice: wasted work
        System.out.println(findUser(1).orElseGet(() -> slowGuest()));  // alice
        System.out.println(findUser(2).orElseGet(OptionalExample::slowGuest)); // (looking up guest) guest

        findUser(1).ifPresent(name -> System.out.println("hi " + name)); // hi alice
        findUser(2).ifPresentOrElse(
                name -> System.out.println("hi " + name),
                () -> System.out.println("no user"));                  // no user
        try {
            findUser(2).orElseThrow(() -> new IllegalArgumentException("user 2 not found"));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());                        // user 2 not found
        }

        // Streams return Optionals when there might be nothing to return
        List<String> pets = List.of("dog", "hamster", "cat");
        System.out.println(pets.stream().filter(p -> p.startsWith("h")).findFirst().orElse("none")); // hamster
        System.out.println(pets.stream().filter(p -> p.startsWith("z")).findFirst().orElse("none")); // none
        pets.stream().max(Comparator.comparingInt(String::length)).ifPresent(System.out::println);   // hamster
    }
}
