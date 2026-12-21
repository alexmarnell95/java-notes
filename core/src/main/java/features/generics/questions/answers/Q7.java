package features.generics.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q7: Extending generic classes.
 *
 * A subclass of a generic class decides what to do with the parent's type parameter:
 * - KEEP it:   class LabelledShelf<T> extends Shelf<T>                  (still generic: T is passed up)
 * - FIX it:    class BookShelf extends Shelf<String>                    (not generic: T is String everywhere)
 * - NARROW it: class NumberShelf<N extends Number> extends Shelf<N>     (generic, but only for Numbers)
 * Whatever you pass up replaces T in the inherited methods. BookShelf inherits add(String) and
 * String get(int), so it can override add(String), and call get(i).length() with no cast.
 *
 * If BookShelf extended the RAW type Shelf (no <String>), T would be erased to Object. The inherited
 * method would be add(Object), so add(String) would no longer override it (@Override won't compile), and
 * get(i) would return Object, so totalLength() would need a cast.
 *
 * Remember:
 * - Subtyping follows the class, not the type argument: a NumberShelf<Integer> IS a Shelf<Integer>, but
 *   it is NOT a Shelf<Number> (generics are invariant, see Q5). A Shelf<? extends Number> accepts it.
 * - A subclass's bound limits the type arguments allowed: new NumberShelf<String>() won't compile.
 * - Always pass type arguments to the parent: extends Shelf<T>, implements Repository<T, ID>. Leaving
 *   them off makes it a raw type, and the generics are silently erased.
 */
public final class Q7 {

    static class Shelf<T> {
        private final List<T> items = new ArrayList<>();

        void add(T item) {
            items.add(item);
        }

        T get(int index) {
            return items.get(index);
        }

        int size() {
            return items.size();
        }
    }

    static final class LabelledShelf<T> extends Shelf<T> {   // keeps T
        private final String label;

        LabelledShelf(String label) {
            this.label = label;
        }

        String label() {
            return label;
        }
    }

    static final class BookShelf extends Shelf<String> {     // fixes T to String
        @Override
        void add(String title) {                              // overrides add(T), with T = String
            if (title.isBlank()) {
                throw new IllegalArgumentException("blank title");
            }
            super.add(title);
        }

        int totalLength() {
            int total = 0;
            for (int i = 0; i < size(); i++) {
                total += get(i).length();                     // get returns a String: no cast
            }
            return total;
        }
    }

    static final class NumberShelf<N extends Number> extends Shelf<N> {  // narrows T to Numbers
        double total() {
            double total = 0;
            for (int i = 0; i < size(); i++) {
                total += get(i).doubleValue();                // allowed because N extends Number
            }
            return total;
        }
    }

    public static void main(String[] args) {
        LabelledShelf<String> fruit = new LabelledShelf<>("Fruit");
        fruit.add("apple");
        fruit.add("pear");
        System.out.println(fruit.label() + ": " + fruit.size() + " items"); // Fruit: 2 items

        BookShelf books = new BookShelf();
        books.add("Dune");
        books.add("Emma");
        System.out.println(books.totalLength());                            // 8
        try {
            books.add(" ");
        } catch (IllegalArgumentException e) {
            System.out.println("rejected: " + e.getMessage());              // rejected: blank title
        }

        NumberShelf<Integer> ints = new NumberShelf<>();
        ints.add(1);
        ints.add(2);
        ints.add(3);
        NumberShelf<Double> doubles = new NumberShelf<>();
        doubles.add(1.5);
        doubles.add(2.5);
        System.out.println(ints.total() + " " + doubles.total());          // 6.0 4.0

        Shelf<Integer> a = ints;               // fine: a NumberShelf<Integer> is a Shelf<Integer>
        // Shelf<Number> b = ints;             <- compile error: incompatible types: NumberShelf<Integer>
        //                                        cannot be converted to Shelf<Number>
        Shelf<? extends Number> c = ints;      // fine: the wildcard accepts any Shelf of a Number subtype
        Shelf<String> d = books;               // fine: a BookShelf is a Shelf<String>
        // NumberShelf<String> e = new NumberShelf<>();
        //                                     <- compile error: type argument String is not within bounds
        //                                        of type-variable N
        System.out.println(a.size() + " " + c.size() + " " + d.size());    // 3 3 2
    }
}
