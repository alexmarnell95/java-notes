package features.collections.examples;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Lists you can't (fully) change. Blocked methods throw UnsupportedOperationException.
 *
 *                                  add?   set?   null allowed?   sees changes to the original?
 *   List.of(...)                   no     no     no              (has no original)
 *   List.copyOf(list)              no     no     no              no: it's a snapshot
 *   Collections.unmodifiableList   no     no     yes             YES: it's a read-only view
 *   Arrays.asList(...)             no     YES    yes             yes, if you pass it an array
 *
 * Set.of, Map.of, Set.copyOf and Map.copyOf work like the List versions.
 */
public final class ImmutableCollectionsExample {

    public static void main(String[] args) {
        List<Integer> original = new ArrayList<>(List.of(1, 2));
        List<Integer> view = Collections.unmodifiableList(original);
        List<Integer> snapshot = List.copyOf(original);
        original.add(3);
        System.out.println(view + " " + snapshot);         // [1, 2, 3] [1, 2]

        attempt("List.of add", () -> List.of(1, 2).add(9));            // List.of add: UnsupportedOperationException
        attempt("view set", () -> view.set(0, 9));                     // view set: UnsupportedOperationException
        List<Integer> fixedSize = Arrays.asList(1, 2);
        attempt("asList set", () -> fixedSize.set(0, 9));              // asList set: worked
        attempt("asList add", () -> fixedSize.add(9));                 // asList add: UnsupportedOperationException
        attempt("List.of null", () -> List.of(1, null));               // List.of null: NullPointerException
        attempt("asList null", () -> Arrays.asList(1, null));          // asList null: worked

        Map<String, Integer> map = Map.of("one", 1);
        attempt("Map.of put", () -> map.put("two", 2));                // Map.of put: UnsupportedOperationException

        List<Integer> changeable = new ArrayList<>(snapshot);          // need to change it? copy it
        changeable.add(4);
        System.out.println(changeable);                    // [1, 2, 4]
    }

    /** Passing the action in as a Runnable keeps each check to one line. */
    static void attempt(String label, Runnable action) {
        try {
            action.run();
            System.out.println(label + ": worked");
        } catch (UnsupportedOperationException | NullPointerException e) {
            System.out.println(label + ": " + e.getClass().getSimpleName());
        }
    }
}
