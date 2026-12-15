package features.memorymodel.examples;

/**
 * Publish data to another thread: plain writes first, then a volatile write; the reader does the
 * volatile read first, then the plain reads.
 */
public final class SafePublicationExample {

    private static long orderId;                    // plain
    private static long quantity;                   // plain
    private static volatile boolean published;      // the flag that carries the happens-before

    public static void main(String[] args) throws InterruptedException {
        Thread reader = new Thread(() -> {
            while (!published) {                    // volatile read first
                Thread.onSpinWait();
            }
            System.out.println("order " + orderId + " qty " + quantity);   // order 7 qty 100
        });
        reader.start();

        orderId = 7;                                // plain writes...
        quantity = 100;
        published = true;                           // ...then the volatile write last
        reader.join();
    }
}
