package features.collections.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * List: ordered, indexed, allows duplicates. ArrayList is the default implementation.
 */
public final class ListExample {

    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        list.add("a");                       // append
        list.add("c");
        list.add(1, "b");                    // insert at index
        list.set(0, "A");                    // replace
        System.out.println(list);            // [A, b, c]
        System.out.println(list.get(1));     // b
        System.out.println(list.indexOf("c") + " " + list.contains("z")); // 2 false
        list.remove("b");                    // by value (list.remove(0) would remove by index)
        list.sort(null);                     // natural order (or pass a Comparator)
        for (String s : list) {
            System.out.print(s + " ");
        }
        System.out.println();
    }
}
