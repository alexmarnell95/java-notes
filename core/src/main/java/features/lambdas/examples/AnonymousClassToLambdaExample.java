package features.lambdas.examples;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A lambda is a short way to write an object with ONE method. You can use one anywhere a FUNCTIONAL
 * INTERFACE (an interface with a single abstract method, such as Comparator or Runnable) is expected.
 * Before Java 8 you'd have written an anonymous class.
 */
public final class AnonymousClassToLambdaExample {

    public static void main(String[] args) {
        List<Integer> numbers = List.of(-7, 2, -4, 9);

        List<Integer> sorted = new ArrayList<>(numbers);
        sorted.sort(new Comparator<Integer>() {                 // a class with no name, created on the spot
            @Override
            public int compare(Integer a, Integer b) {
                return Integer.compare(Math.abs(a), Math.abs(b));
            }
        });
        System.out.println(sorted);                             // [2, -4, -7, 9]

        List<Integer> again = new ArrayList<>(numbers);         // a fresh copy: List.of can't be sorted
        again.sort((a, b) -> Integer.compare(Math.abs(a), Math.abs(b))); // only the parameters and body are left
        System.out.println(again);                              // [2, -4, -7, 9]

        again.sort(Comparator.comparingInt(Math::abs));         // shorter still
        System.out.println(again);                              // [2, -4, -7, 9]
    }
}
