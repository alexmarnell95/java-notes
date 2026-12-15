package algorithms.objectpool.questions.answers;

import algorithms.objectpool.examples.ObjectPool;

/**
 * Q2: Resetting objects, and catching use-after-release.
 *
 * Pooling brings back bugs that the GC normally prevents:
 * 1. STALE DATA: a reused object still holds the previous user's values. If the next user doesn't set
 *    EVERY field, old data leaks through (here, a discount from the previous order). Fix: a reset() that
 *    clears every field, called by the pool on release (or acquire), so users can't forget.
 * 2. USE AFTER RELEASE: code keeps a reference after releasing the object, while the pool has already
 *    handed it to someone else. Two "owners" now write to one object. Silent data corruption.
 * 3. DOUBLE RELEASE: the same object is released twice, so it's in the free list twice, and two later
 *    acquires get the SAME object.
 * Debug checks catch 3 (and some of 2): track which objects are in use (an IdentityHashMap, or an
 * "inUse" flag in the object), and throw on an invalid release. Use-after-release needs a flag that the
 * object's own methods check. These checks cost time, so production systems often enable them only in
 * tests, or with a flag.
 *
 * Remember:
 * - Reset EVERY field on release. Never rely on users to overwrite everything.
 * - After release(o), forget o: set your reference to null.
 * - Add debug checks for double release / use-after-release, at least in tests.
 */
public final class Q2 {

    static final class Order {
        long id;
        long quantity;
        long discount;                     // optional field: easy to forget
        boolean released;

        void reset() {
            id = 0;
            quantity = 0;
            discount = 0;
        }

        void setQuantity(long value) {
            if (released) {
                throw new IllegalStateException("order " + id + " used after release");
            }
            quantity = value;
        }

        @Override
        public String toString() {
            return "Order{id=" + id + ", quantity=" + quantity + ", discount=" + discount + "}";
        }
    }

    public static void main(String[] args) {
        ObjectPool<Order> noReset = new ObjectPool<>(1, Order::new, order -> { }, false);
        Order first = noReset.acquire();
        first.id = 1;
        first.quantity = 100;
        first.discount = 5;                              // this order had a discount
        noReset.release(first);
        Order second = noReset.acquire();
        second.id = 2;
        second.quantity = 300;                           // no discount set: but the old one is still there
        System.out.println("without reset: " + second);

        ObjectPool<Order> pool = new ObjectPool<>(2, Order::new, order -> {
            order.reset();
            order.released = true;
        }, true);
        Order order = pool.acquire();
        order.released = false;
        order.id = 3;
        order.discount = 5;
        pool.release(order);
        Order next = pool.acquire();
        next.released = false;
        System.out.println("with reset:    " + next + "  (a fresh, clean object)");
        pool.release(next);

        try {
            next.setQuantity(10);                        // still holding it after release
        } catch (IllegalStateException e) {
            System.out.println("caught: " + e.getMessage());
        }
        try {
            pool.release(next);                          // and releasing it again
        } catch (IllegalStateException e) {
            System.out.println("caught: " + e.getMessage().substring(0, e.getMessage().indexOf(':')));
        }
        // without reset: Order{id=2, quantity=300, discount=5}     <- the previous order's discount!
        // with reset:    Order{id=0, quantity=0, discount=0}  (a fresh, clean object)
        // caught: order 0 used after release
        // caught: released twice, or not from this pool
    }
}
