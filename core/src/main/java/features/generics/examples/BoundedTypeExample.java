package features.generics.examples;

/**
 * A bounded type parameter: <T extends Number> means T must be Number or a subclass, so Number's methods
 * can be called on it.
 */
public final class BoundedTypeExample {

    static <T extends Number> double average(T[] values) {
        double total = 0;
        for (T value : values) {
            total += value.doubleValue();               // allowed because T extends Number
        }
        return total / values.length;
    }

    static <T extends Comparable<T>> T larger(T a, T b) {
        return a.compareTo(b) >= 0 ? a : b;             // allowed because T is Comparable
    }

    public static void main(String[] args) {
        System.out.println(average(new Integer[] {1, 2, 3, 4}));  // 2.5
        System.out.println(larger("apple", "banana"));            // banana
        // average(new String[] {"a"});                 <- compile error: String isn't a Number
    }
}
