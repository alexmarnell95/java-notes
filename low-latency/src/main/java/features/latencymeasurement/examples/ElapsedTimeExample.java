package features.latencymeasurement.examples;

import java.util.concurrent.TimeUnit;

/**
 * Timing an operation: System.nanoTime() differences, never currentTimeMillis().
 */
public final class ElapsedTimeExample {

    public static void main(String[] args) throws InterruptedException {
        long start = System.nanoTime();
        Thread.sleep(20);
        long elapsedNanos = System.nanoTime() - start;
        System.out.println("took " + TimeUnit.NANOSECONDS.toMillis(elapsedNanos) + " ms");   // took ~20-31 ms
    }
}
