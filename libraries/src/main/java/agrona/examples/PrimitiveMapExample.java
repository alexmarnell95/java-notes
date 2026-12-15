package agrona.examples;

import org.agrona.collections.Int2IntHashMap;
import org.agrona.collections.Long2ObjectHashMap;
import support.JvmFlags;

/**
 * Maps with primitive keys and values: no boxing, no garbage on updates.
 */
public final class PrimitiveMapExample {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, PrimitiveMapExample.class, args)) {
            return;
        }
        Int2IntHashMap stock = new Int2IntHashMap(-1);          // -1 is returned for missing keys
        stock.put(1001, 50);
        stock.put(1002, 0);
        System.out.println(stock.get(1001) + " " + stock.get(1002) + " " + stock.get(9999));   // 50 0 -1

        Long2ObjectHashMap<String> users = new Long2ObjectHashMap<>();
        users.put(42L, "alice");
        System.out.println(users.get(42L) + " " + users.get(43L));                              // alice null
    }
}
