package features.varhandles.examples;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * Atomic and ordered access to array elements: the index is the second argument.
 */
public final class ArrayVarHandleExample {

    private static final VarHandle SLOTS = MethodHandles.arrayElementVarHandle(Object[].class);

    public static void main(String[] args) {
        Object[] slots = new Object[8];
        SLOTS.setRelease(slots, 3, "order-1");                          // publish into slot 3
        boolean claimed = SLOTS.compareAndSet(slots, 3, "order-1", null);   // take it, only if it's still there
        System.out.println("claimed: " + claimed + ", slot now " + SLOTS.getAcquire(slots, 3));   // claimed: true, slot now null
    }
}
