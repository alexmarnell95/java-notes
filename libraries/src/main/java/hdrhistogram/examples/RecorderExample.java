package hdrhistogram.examples;

import org.HdrHistogram.Histogram;
import org.HdrHistogram.Recorder;

/**
 * A Recorder: any thread records (wait-free), and the reporter takes an interval snapshot.
 */
public final class RecorderExample {

    public static void main(String[] args) throws InterruptedException {
        Recorder recorder = new Recorder(3);

        Thread worker = Thread.ofPlatform().start(() -> {
            for (int i = 1; i <= 10_000; i++) {
                recorder.recordValue(i % 100 + 1);
            }
        });
        worker.join();

        Histogram interval = recorder.getIntervalHistogram();       // everything since the last call
        System.out.println("count " + interval.getTotalCount() + ", p99 " + interval.getValueAtPercentile(99));   // count 10000, p99 99
        System.out.println("next interval count " + recorder.getIntervalHistogram().getTotalCount());              // 0
    }
}
