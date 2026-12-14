package features.reflection.examples;

import java.lang.reflect.Field;

/**
 * Read and write a private field with setAccessible(true). For frameworks and tools, not normal code.
 */
public final class FieldAccessExample {

    static final class Account {
        private long balance = 100;
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Account account = new Account();
        Field balance = Account.class.getDeclaredField("balance");
        balance.setAccessible(true);                     // bypass the private check
        System.out.println(balance.getLong(account));    // 100
        balance.setLong(account, 999);
        System.out.println(balance.getLong(account));    // 999
    }
}
