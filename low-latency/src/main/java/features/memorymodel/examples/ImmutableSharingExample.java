package features.memorymodel.examples;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Immutable objects (records: all fields final) plus a concurrent collection: safe to share, no locks.
 */
public final class ImmutableSharingExample {

    record Quote(String symbol, long bid, long ask) {
    }

    private static final ConcurrentMap<String, Quote> LATEST = new ConcurrentHashMap<>();

    public static void main(String[] args) throws InterruptedException {
        Thread writer = new Thread(() -> LATEST.put("VOD.L", new Quote("VOD.L", 7_214, 7_216)));
        writer.start();
        writer.join();

        Quote quote = LATEST.get("VOD.L");          // fully constructed, guaranteed
        System.out.println(quote);                   // Quote[symbol=VOD.L, bid=7214, ask=7216]
    }
}
