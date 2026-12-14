package features.generics.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q1: Why generics exist.
 *
 * Without generics, a collection holds plain Objects. You must cast when reading, and a wrong element
 * is only discovered at RUNTIME with a ClassCastException, often far from where it was added.
 * Generics move that check to COMPILE time, and remove the casts.
 *
 * Remember:
 * - Generics = compile-time type safety, and no casts.
 * - A "raw type" is a generic type used without type arguments (List instead of List<String>).
 *   It exists only for compatibility with pre-Java-5 code. Never use one in new code.
 */
public final class Q1 {

    @SuppressWarnings({"rawtypes", "unchecked"}) // deliberately using raw types to show the problem
    static void withoutGenerics() {
        List list = new ArrayList();
        list.add("hello");
        list.add(42);                         // nothing stops this
        try {
            for (Object o : list) {
                String s = (String) o;        // a cast is needed, and it fails on the Integer
                System.out.println(s);
            }
        } catch (ClassCastException e) {
            System.out.println("runtime failure: " + e.getMessage());
        }
    }

    static void withGenerics() {
        List<String> list = new ArrayList<>();
        list.add("hello");
        // list.add(42);                      <- compile error: the mistake is caught immediately
        String s = list.get(0);               // no cast needed
        System.out.println(s);
    }

    public static void main(String[] args) {
        withoutGenerics();
        withGenerics();
    }
}
