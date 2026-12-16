package features.keywords.questions.answers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Q5: final is not immutable.
 *
 * What each final in Basket stops:
 *   final class Basket            no subclass can add mutable state or override methods. Needed for
 *                                 immutability, but not enough on its own.
 *   private final String owner    can't be reassigned, AND String itself is immutable -> truly fixed.
 *   private final List items      can't point at another list, but the LIST can change: the caller
 *                                 still holds the list it passed in, and items() hands it out again.
 *   private final int[] quantities  same: arrays are always mutable.
 *
 * To make it immutable (as in OOP Q3, and OOP's ImmutableClassExample):
 * - COPY mutable inputs in the constructor (List.copyOf, array.clone()), so the caller's object
 *   is no longer connected.
 * - Never hand out mutable internals: List.copyOf gives an unmodifiable list, and return a copy of
 *   arrays (or don't expose arrays at all).
 * - Keep the fields private final and the class final.
 * A record does the final parts for you, but NOT the copying: a record with a List component needs a
 * compact constructor that copies it.
 *
 * Remember:
 * - final stops reassignment of the VARIABLE, not changes to the OBJECT it points to.
 * - Immutable = final class + private final fields + defensive copies in and out.
 * - List.copyOf (unmodifiable copy) and array.clone() are the usual tools.
 */
public final class Q5 {

    static final class Basket {
        private final String owner;
        private final List<String> items;
        private final int[] quantities;

        Basket(String owner, List<String> items, int[] quantities) {
            this.owner = owner;
            this.items = items;
            this.quantities = quantities;
        }

        List<String> items() {
            return items;
        }

        int[] quantities() {
            return quantities;
        }

        @Override
        public String toString() {
            return owner + " " + items + " " + Arrays.toString(quantities);
        }
    }

    static final class ImmutableBasket {
        private final String owner;
        private final List<String> items;
        private final int[] quantities;

        ImmutableBasket(String owner, List<String> items, int[] quantities) {
            this.owner = owner;
            this.items = List.copyOf(items);                 // copy in: unmodifiable
            this.quantities = quantities.clone();            // copy in
        }

        List<String> items() {
            return items;                                    // already unmodifiable
        }

        int[] quantities() {
            return quantities.clone();                       // copy out
        }

        @Override
        public String toString() {
            return owner + " " + items + " " + Arrays.toString(quantities);
        }
    }

    public static void main(String[] args) {
        List<String> items = new ArrayList<>(List.of("apple", "bread"));
        int[] quantities = {3, 1};
        Basket basket = new Basket("alice", items, quantities);
        ImmutableBasket safe = new ImmutableBasket("alice", items, quantities);

        items.add("cake");                                   // change the caller's list
        quantities[0] = 99;                                  // and array
        basket.items().add("dessert");                       // and through the getters
        basket.quantities()[1] = 50;
        System.out.println("all-final Basket: " + basket);

        safe.quantities()[1] = 50;                           // changes only a copy
        try {
            safe.items().add("dessert");
        } catch (UnsupportedOperationException e) {
            System.out.println("ImmutableBasket.items().add: UnsupportedOperationException");
        }
        System.out.println("ImmutableBasket:  " + safe);
        // all-final Basket: alice [apple, bread, cake, dessert] [99, 50]
        // ImmutableBasket.items().add: UnsupportedOperationException
        // ImmutableBasket:  alice [apple, bread] [3, 1]
    }
}
