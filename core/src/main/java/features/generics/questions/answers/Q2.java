package features.generics.questions.answers;

/**
 * Q2: Generic classes.
 *
 * Remember:
 * - A type parameter is declared after the class name: class Box<T>. Inside the class, T is used like any
 *   other type.
 * - Naming conventions: T (type), E (element), K and V (key and value), R (result), and A, B... for several.
 * - The diamond <> lets the compiler infer the type arguments: Box<String> box = new Box<>("hi");
 * - Type arguments must be reference types: Box<int> doesn't compile, so use Box<Integer>.
 * - Records can be generic too: record Pair<A, B>(A first, B second).
 */
public final class Q2 {

    static final class Box<T> {
        private T value;

        Box(T value) {
            this.value = value;
        }

        T get() {
            return value;
        }

        void set(T value) {
            this.value = value;
        }
    }

    record Pair<A, B>(A first, B second) {
    }

    public static void main(String[] args) {
        Box<String> name = new Box<>("Alice");
        Box<Integer> count = new Box<>(3);
        count.set(count.get() + 1);         // no casts: get() returns Integer
        // name.set(5);                     <- compile error: a Box<String> only accepts Strings

        Pair<String, Integer> pair = new Pair<>("age", 30);
        System.out.println(name.get() + ", " + count.get() + ", " + pair);
    }
}
