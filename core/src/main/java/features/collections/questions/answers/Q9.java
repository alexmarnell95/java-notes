package features.collections.questions.answers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Q9: Immutable and unmodifiable collections.
 *
 *                                add/remove   set(i, x)   nulls    sees changes to the original?
 *   List.of(...)                 no           no          NO       n/a (there is no original)
 *   List.copyOf(list)            no           no          NO       no: it's a snapshot
 *   Collections.unmodifiableList no           no          yes      YES: it's a read-only VIEW
 *   Arrays.asList(array)         no           YES         yes      YES: backed by the array
 *
 * Remember:
 * - "Unmodifiable" means YOU can't change it through this reference. "Immutable" means NOBODY can change
 *   it. unmodifiableList is unmodifiable but not immutable.
 * - List.of / Set.of / Map.of reject nulls (NullPointerException), and Set.of / Map.of reject duplicates.
 * - Arrays.asList is FIXED-SIZE: add throws, but set works and writes through to the array.
 * - Trying to modify an unmodifiable collection throws UnsupportedOperationException.
 */
public final class Q9 {

    static void tryAdd(String label, List<String> list) {
        try {
            list.add("x");
            System.out.println(label + ": add worked");
        } catch (UnsupportedOperationException e) {
            System.out.println(label + ": add -> UnsupportedOperationException");
        }
    }

    public static void main(String[] args) {
        List<String> original = new ArrayList<>(List.of("a", "b"));
        List<String> copy = List.copyOf(original);
        List<String> view = Collections.unmodifiableList(original);
        String[] array = {"a", "b"};
        List<String> asList = Arrays.asList(array);

        tryAdd("List.of           ", List.of("a"));
        tryAdd("List.copyOf       ", copy);
        tryAdd("unmodifiableList  ", view);
        tryAdd("Arrays.asList     ", asList);

        asList.set(0, "z");
        System.out.println("Arrays.asList set writes through: array[0] = " + array[0]); // z

        original.add("c");
        System.out.println("copy after original changed: " + copy); // [a, b]
        System.out.println("view after original changed: " + view); // [a, b, c]

        try {
            List.of("a", null);
        } catch (NullPointerException e) {
            System.out.println("List.of rejects null");
        }
    }
}
