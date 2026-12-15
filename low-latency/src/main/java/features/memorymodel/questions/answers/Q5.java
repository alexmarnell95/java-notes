package features.memorymodel.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q5: Safe publication, final fields and escaping this.
 *
 * PUBLISHING an object = making it reachable by other threads (storing it in a shared field, a
 * collection, passing it to another thread). SAFE publication makes sure other threads see it FULLY
 * constructed. Without it, another thread could see the reference, but default values (0, null) in its
 * fields, because the writes inside the constructor may become visible after the write of the reference.
 * Safe ways to publish: a volatile field (or AtomicReference), a final field of an object that was
 * itself safely published, a lock, a concurrent collection (ConcurrentHashMap, BlockingQueue...), or a
 * static initialiser.
 *
 * FINAL FIELDS: the JMM guarantees that once the constructor finishes, any thread that sees the object
 * sees the final fields' values, EVEN IF the object was published unsafely. Immutable objects (all
 * fields final, like records) are therefore thread-safe however they're shared. This holds only if
 * `this` doesn't ESCAPE during construction.
 *
 * ESCAPING THIS: if a constructor hands out `this` (registers a listener, starts a thread, stores it in a
 * static field) BEFORE it finishes, others can see the object half-built, with even final fields still
 * at their defaults. The demo shows this happening in a single thread.
 *
 * DOUBLE-CHECKED LOCKING: check without the lock, then lock and check again. The field MUST be volatile.
 * Without it, another thread can see the non-null reference before the constructor's writes. Or skip it
 * entirely: the holder-class idiom (a static field in a nested class) is lazy and safe for free.
 *
 * Remember:
 * - Publish shared objects safely: volatile, final, locks, concurrent collections, or static init.
 * - Make objects immutable (final fields, records) where you can: then they're safe however they're shared.
 * - Never let `this` escape from a constructor (no listeners, threads or static registries in constructors).
 * - Double-checked locking needs volatile. Prefer the holder-class idiom.
 */
public final class Q5 {

    static final List<Account> REGISTRY = new ArrayList<>();

    static final class Account {
        private final long balance;

        Account(long openingBalance) {
            REGISTRY.add(this);                  // `this` escapes BEFORE balance is set
            audit(this);
            this.balance = openingBalance;
        }

        static void audit(Account account) {
            System.out.println("audit sees balance " + account.balance + " (a final field, not yet set!)");
        }
    }

    static final class ExpensiveConfig {
        final String value;

        ExpensiveConfig() {
            value = "loaded";
        }
    }

    private static volatile ExpensiveConfig config;     // volatile is REQUIRED for double-checked locking

    static ExpensiveConfig config() {
        ExpensiveConfig local = config;                // read the volatile once
        if (local == null) {
            synchronized (Q5.class) {
                local = config;
                if (local == null) {
                    local = new ExpensiveConfig();
                    config = local;                     // safe publication through the volatile write
                }
            }
        }
        return local;
    }

    static final class Holder {                         // the simpler alternative: lazy and thread-safe
        static final ExpensiveConfig INSTANCE = new ExpensiveConfig();
    }

    public static void main(String[] args) {
        Account account = new Account(1_000);
        System.out.println("after the constructor: " + account.balance);
        System.out.println("double-checked: " + config().value + ", same instance? " + (config() == config()));
        System.out.println("holder idiom: " + Holder.INSTANCE.value);
        // audit sees balance 0 (a final field, not yet set!)
        // after the constructor: 1000
        // double-checked: loaded, same instance? true
        // holder idiom: loaded
    }
}
