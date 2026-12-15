package algorithms.ringbuffer.examples;

/**
 * Using the SPSC ring buffer: one producer thread offers, one consumer thread polls.
 */
public final class SpscRingBufferExample {

    public static void main(String[] args) throws InterruptedException {
        SpscRingBuffer<String> ring = new SpscRingBuffer<>(8);
        Thread consumer = new Thread(() -> {
            int received = 0;
            while (received < 3) {
                String message = ring.poll();
                if (message == null) {
                    Thread.onSpinWait();
                } else {
                    System.out.println("got " + message);   // got order-1, got order-2, got order-3
                    received++;
                }
            }
        });
        consumer.start();
        for (int i = 1; i <= 3; i++) {
            while (!ring.offer("order-" + i)) {               // full: wait and retry
                Thread.onSpinWait();
            }
        }
        consumer.join();
    }
}
