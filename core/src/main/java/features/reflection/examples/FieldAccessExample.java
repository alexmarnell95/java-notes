package features.reflection.examples;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.util.ArrayList;

/**
 * Read and write a private field with setAccessible(true). For frameworks and tools, not normal code: it skips the
 * class's own checks, so an object can end up invalid, and renaming the field breaks you with no compile error.
 *
 * It doesn't work on the JDK's own classes: since Java 17 its modules are closed ("strong encapsulation"), and
 * you get an InaccessibleObjectException unless the program is started with --add-opens. It also can't change
 * record fields or static final fields.
 */
public final class FieldAccessExample {

    static final class Account {
        private long balance = 100;
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Account account = new Account();
        Field balance = Account.class.getDeclaredField("balance"); // getField only finds public ones
        balance.setAccessible(true);                     // bypass the private check
        System.out.println(balance.getLong(account));    // 100
        balance.setLong(account, -999);                  // get/set for objects, getLong/setLong for a long...
        System.out.println(account.balance);             // -999: no validation

        Field size = ArrayList.class.getDeclaredField("size"); // finding it is fine...
        try {
            size.setAccessible(true);                    // ...but opening it isn't
        } catch (InaccessibleObjectException e) {
            System.out.println("the JDK says no");       // the JDK says no
        }
    }
}
