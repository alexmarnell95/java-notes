package features.keywords.examples;

/**
 * static: the member belongs to the CLASS, not to any one object. There is one copy, shared by all
 * instances, and you use it through the class name: Order.MAX_QUANTITY, Order.of(...).
 *
 * Use static for:
 * - CONSTANTS: static final, named in UPPER_CASE. One copy instead of one per object.
 * - Methods that only use their PARAMETERS (no fields): helpers such as Math.max, validation.
 * - FACTORY METHODS: Order.of(...), List.of(...), Integer.valueOf(...). They can validate, cache, pick
 *   a subclass, and have a meaningful name, which a constructor can't.
 * - main, which runs before any object exists.
 *
 * Be careful with:
 * - Static MUTABLE fields (like `created` below): global state shared by every caller and thread.
 *   Hard to test, and not thread-safe unless you make it so (Q3).
 * - Static methods can't be overridden (Q2) or easily replaced in tests. If you might want another
 *   implementation, use an instance method on an object you pass in.
 * - A static method has no `this`, so it can't use instance fields without being given an object.
 */
public final class StaticExample {

    static final class Order {
        static final int MAX_QUANTITY = 1_000;          // constant: one copy, never changes
        private static int created;                     // shared mutable state: one counter for all orders

        private final long id;                          // instance fields: each order has its own
        private final int quantity;

        private Order(long id, int quantity) {
            this.id = id;
            this.quantity = quantity;
            created++;
        }

        /** Static factory: validates first, and has a name that says what it does. */
        static Order of(long id, int quantity) {
            if (!isValidQuantity(quantity)) {
                throw new IllegalArgumentException("bad quantity: " + quantity);
            }
            return new Order(id, quantity);
        }

        /** Uses only its parameter: no reason to need an Order to call it. */
        static boolean isValidQuantity(int quantity) {
            return quantity > 0 && quantity <= MAX_QUANTITY;
        }

        static int created() {
            return created;
        }

        /** Uses this order's fields: must be an instance method. */
        String describe() {
            return "order " + id + " for " + quantity;
        }
    }

    public static void main(String[] args) {
        System.out.println("max quantity: " + Order.MAX_QUANTITY);              // no object needed
        System.out.println("is 5,000 valid? " + Order.isValidQuantity(5_000));
        Order first = Order.of(1, 10);
        Order second = Order.of(2, 20);
        System.out.println(first.describe() + ", " + second.describe());
        System.out.println("orders created: " + Order.created());              // shared by both
        // max quantity: 1000
        // is 5,000 valid? false
        // order 1 for 10, order 2 for 20
        // orders created: 2
    }
}
