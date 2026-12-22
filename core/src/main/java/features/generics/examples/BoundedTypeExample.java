package features.generics.examples;

import java.util.List;

/**
 * A bounded type parameter: <T extends Number> means T must be Number or a subclass, so Number's methods
 * can be called on it. With a plain <T>, only Object's methods are available. "extends" is used for
 * interfaces too, and several bounds are joined with &: <T extends Number & Comparable<T>>.
 */
public final class BoundedTypeExample {

    static <T extends Number> double average(T[] values) {
        double total = 0;
        for (T value : values) {
            total += value.doubleValue();               // allowed because T extends Number
        }
        return total / values.length;
    }

    /** The smallest element. compareTo < 0 means "comes before". */
    static <T extends Comparable<T>> T min(List<T> list) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("empty list");
        }
        T smallest = list.get(0);
        for (T item : list) {
            if (item.compareTo(smallest) < 0) {         // allowed because T is Comparable. (< doesn't work on objects)
                smallest = item;
            }
        }
        return smallest;
    }

    public static void main(String[] args) {
        System.out.println(average(new Integer[] {1, 2, 3, 4}));      // 2.5
        System.out.println(min(List.of("pear", "apple", "fig")));     // apple
        System.out.println(min(List.of(2.5, 1.5)));                   // 1.5
        // average(new String[] {"a"});                 <- compile error: String isn't a Number
        // min(List.of(new Object()));                  <- compile error: Object isn't Comparable
    }
}
