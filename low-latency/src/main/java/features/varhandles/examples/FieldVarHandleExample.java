package features.varhandles.examples;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * A static final VarHandle for a field, used for an atomic increment and a release/acquire pair.
 */
public final class FieldVarHandleExample {

    private long count;

    private static final VarHandle COUNT;

    static {
        try {
            COUNT = MethodHandles.lookup().findVarHandle(FieldVarHandleExample.class, "count", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static void main(String[] args) {
        FieldVarHandleExample counter = new FieldVarHandleExample();
        COUNT.getAndAdd(counter, 5L);                           // atomic +=  (note 5L: types must match)
        COUNT.compareAndSet(counter, 5L, 10L);                  // atomic "if 5 then 10"
        COUNT.setRelease(counter, 11L);                         // ordered write (cheap)
        System.out.println((long) COUNT.getAcquire(counter));   // 11
    }
}
