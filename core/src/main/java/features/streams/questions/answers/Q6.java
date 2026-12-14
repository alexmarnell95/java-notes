package features.streams.questions.answers;

import java.util.Comparator;
import java.util.Optional;

/**
 * Q6: Optional.
 *
 * Optional is a box that either holds a value or is empty. Methods like findFirst and max return one,
 * because there may be no result, and it makes the caller deal with that case.
 *
 * orElse(x) ALWAYS evaluates x, even when the Optional has a value. orElseGet(() -> x) only evaluates it
 * when the Optional is empty. Use orElseGet when the default is expensive, or has side effects.
 *
 * Remember:
 * - get() throws NoSuchElementException if empty. It's no safer than a null check you forgot. Use
 *   orElse, orElseGet, orElseThrow, ifPresent, ifPresentOrElse, or map/filter instead.
 * - Optional is for RETURN values. Don't use it for fields, method parameters or collections of Optionals.
 * - Never return null from a method declared to return Optional. Return Optional.empty().
 */
public final class Q6 {

    static String expensiveDefault() {
        System.out.println("  (computing default)");
        return "nobody";
    }

    public static void main(String[] args) {
        String parisian = Q2.PEOPLE.stream()
                .filter(p -> p.city().equals("Paris"))
                .map(Q2.Person::name)
                .findFirst()
                .orElse("nobody");
        System.out.println("first in Paris: " + parisian);

        Optional<Q2.Person> oldest = Q2.PEOPLE.stream().max(Comparator.comparingInt(Q2.Person::age));
        oldest.ifPresent(p -> System.out.println("oldest: " + p.name()));

        Optional<String> found = Optional.of("Alice");
        System.out.println("orElse:    " + found.orElse(expensiveDefault()));           // default computed anyway
        System.out.println("orElseGet: " + found.orElseGet(Q6::expensiveDefault));     // default not computed

        String madrid = Q2.PEOPLE.stream().filter(p -> p.city().equals("Madrid"))
                .map(Q2.Person::name).findFirst().orElseGet(Q6::expensiveDefault);     // now it is
        System.out.println("first in Madrid: " + madrid);
    }
}
