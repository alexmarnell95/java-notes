package features.generics.examples;

/**
 * A generic class: the type parameter T is chosen by whoever creates the object.
 */
public final class GenericClassExample {

    static final class Holder<T> {
        private final T value;

        Holder(T value) {
            this.value = value;
        }

        T get() {
            return value;
        }

        boolean isPresent() {
            return value != null;
        }
    }

    public static void main(String[] args) {
        Holder<String> text = new Holder<>("hello");   // diamond <>: type inferred from the left-hand side
        Holder<Integer> number = new Holder<>(42);
        String s = text.get();                          // no cast
        int n = number.get();                           // auto-unboxed
        System.out.println(s + " " + n);
    }
}
