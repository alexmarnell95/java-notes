package chroniclemap.examples;

import net.openhft.chronicle.map.ChronicleMap;
import support.JvmFlags;

/**
 * Create a sized, off-heap map and use it like any other Map.
 */
public final class InMemoryMapExample {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, InMemoryMapExample.class, args)) {
            return;
        }
        try (ChronicleMap<String, Integer> stock = ChronicleMap.of(String.class, Integer.class)
                .name("stock")
                .entries(1_000)              // expected number of entries
                .averageKey("SKU-12345")     // typical key, for variable-size keys
                .create()) {
            stock.put("SKU-00001", 40);
            stock.merge("SKU-00001", -5, Integer::sum);       // atomic update
            System.out.println(stock.get("SKU-00001"));       // 35
        }
    }
}
