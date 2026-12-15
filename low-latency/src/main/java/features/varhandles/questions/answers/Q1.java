package features.varhandles.questions.answers;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * Q1: Creating a VarHandle for a field and an array.
 *
 * MethodHandles.lookup().findVarHandle(DeclaringClass.class, "fieldName", fieldType.class)
 * MethodHandles.lookup().findStaticVarHandle(...)                 for a static field
 * MethodHandles.arrayElementVarHandle(long[].class)               for array elements (index as an argument)
 *
 * The calls take the object first (for an instance field), then the array index (for arrays), then any
 * values:   COUNT.get(obj)   COUNT.set(obj, 5)   ELEMENTS.set(array, index, value)
 * The compiler can't check the types: get() is declared to return Object, and set() takes any arguments.
 * At run time they're converted like a method call: an int argument for a long field is WIDENED (fine),
 * but casting a long result to (int) fails with WrongMethodTypeException. Cast results to the field's
 * exact type ((int) QUANTITY.get(obj)), and pass long literals for long fields (5L) to be clear.
 *
 * static final matters: the JIT treats a static final VarHandle as a constant and compiles each call
 * down to a plain memory access (plus whatever fences the mode needs). A VarHandle in a non-final or
 * instance field is MUCH slower. lookup() checks access rights, so private fields work from inside the class.
 *
 * Remember:
 * - private static final VarHandle X = MethodHandles.lookup().findVarHandle(Owner.class, "x", long.class);
 *   (in a static initialiser: it throws checked exceptions, wrap them in ExceptionInInitializerError).
 * - Arguments: (object, [index], values...). Cast results to the field's exact type. Mistakes fail at
 *   RUN time, not compile time.
 * - Always static final, or it's slow.
 */
public final class Q1 {

    static final class Order {
        private int quantity;
        private static int created;
    }

    private static final VarHandle QUANTITY;
    private static final VarHandle CREATED;
    private static final VarHandle LONG_ELEMENTS = MethodHandles.arrayElementVarHandle(long[].class);

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            QUANTITY = lookup.findVarHandle(Order.class, "quantity", int.class);
            CREATED = lookup.findStaticVarHandle(Order.class, "created", int.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static void main(String[] args) {
        Order order = new Order();
        QUANTITY.set(order, 100);
        int quantity = (int) QUANTITY.get(order);
        System.out.println("quantity via VarHandle: " + quantity + ", via the field: " + order.quantity);

        CREATED.set(1);                                         // static: no object argument
        System.out.println("static field: " + (int) CREATED.get());

        long[] prices = new long[4];
        LONG_ELEMENTS.set(prices, 2, 7_215L);                   // (array, index, value)
        System.out.println("prices[2]: " + (long) LONG_ELEMENTS.get(prices, 2));

        try {
            int wrong = (int) LONG_ELEMENTS.get(prices, 2);    // the element is a long, not an int
            System.out.println(wrong);
        } catch (RuntimeException e) {
            System.out.println("wrong type at run time: " + e.getClass().getSimpleName());
        }
        // quantity via VarHandle: 100, via the field: 100
        // static field: 1
        // prices[2]: 7215
        // wrong type at run time: WrongMethodTypeException
    }
}
