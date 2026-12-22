package features.generics.examples;

import java.util.List;

/**
 * A generic class: the type parameter T is chosen by whoever creates the object, and is then fixed for that
 * object. A class (or record) can have several type parameters.
 */
public final class GenericClassExample {

    static final class Holder<T> {
        private T value;

        Holder(T value) {
            this.value = value;
        }

        T get() {
            return value;
        }

        void replace(T newValue) {                      // only accepts a T
            value = newValue;
        }
    }

    record Labelled<L, V>(L label, V value) {           // two type parameters
    }

    public static void main(String[] args) {
        Holder<String> text = new Holder<>("hello");    // diamond <>: type inferred from the left-hand side
        String s = text.get();                          // no cast
        text.replace(s + "!");
        // text.replace(42);                            <- compile error: int cannot be converted to String
        System.out.println(text.get());                 // hello!

        Holder<Double> number = new Holder<>(1.5);      // type arguments must be objects: Double, not double
        number.replace(number.get() * 2);               // unboxed, doubled, boxed again
        System.out.println(number.get());               // 3.0

        Labelled<String, List<Integer>> scores = new Labelled<>("scores", List.of(1, 2));
        System.out.println(scores.label() + scores.value()); // scores[1, 2]
    }
}
