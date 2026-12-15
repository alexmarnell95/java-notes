package hdrhistogram.questions.answers;

import org.HdrHistogram.Histogram;

/**
 * Q3: Coordinated omission.
 *
 * A load tester that waits for each response before sending the next request "coordinates" with the
 * server. When the server STALLS, the tester stops sending too, so the requests that SHOULD have been
 * sent during the stall are never made, and never measured. Only one slow result is recorded, for a
 * stall that would have hurt about 200 real users. (A real user, or a market feed, doesn't wait politely.)
 *
 * The simulation (simulated time, no real sleeps): one request every 1 ms for 2 s, each served in 100 µs,
 * but the server freezes from 500 ms to 700 ms.
 *   NAIVE      latency = end - ACTUAL send time. Requests sent late, after the stall, look fast.
 *   CORRECTED  latency = end - INTENDED send time (when the schedule said it should be sent).
 * recordValueWithExpectedInterval(value, interval) is an alternative fix. For a value bigger than the
 * expected interval, it adds the missing samples (value - interval, value - 2 x interval, ...).
 *
 * The naive p99 says 0.1 ms. The truth is about 180 ms. Wrong by over 1,000 times, and the bad numbers
 * are exactly the ones you were trying to measure.
 *
 * Remember:
 * - Measure latency from the INTENDED start time, using a fixed-rate schedule. Not from when the
 *   (possibly delayed) request actually went out.
 * - Tools that do this: wrk2, Gil Tene's jHiccup, and HdrHistogram's recordValueWithExpectedInterval.
 * - If a benchmark's max is far above its p99.9 with very few samples near it, suspect coordinated omission.
 */
public final class Q3 {

    static final long INTERVAL_US = 1_000;           // one request per ms
    static final long SERVICE_US = 100;
    static final long STALL_START = 500_000;
    static final long STALL_END = 700_000;

    static long serve(long sendTime) {
        long start = sendTime >= STALL_START && sendTime < STALL_END ? STALL_END : sendTime;
        return start + SERVICE_US;
    }

    static void print(String label, Histogram h) {
        System.out.printf("%-40s count %,5d  p50 %,7.1f ms  p90 %,7.1f ms  p99 %,7.1f ms  max %,7.1f ms%n", label, h.getTotalCount(),
                h.getValueAtPercentile(50) / 1_000.0, h.getValueAtPercentile(90) / 1_000.0,
                h.getValueAtPercentile(99) / 1_000.0, h.getMaxValue() / 1_000.0);
    }

    public static void main(String[] args) {
        Histogram naive = new Histogram(60_000_000L, 3);
        Histogram corrected = new Histogram(60_000_000L, 3);
        Histogram withInterval = new Histogram(60_000_000L, 3);

        long now = 0;
        for (int i = 0; i < 2_000; i++) {
            long intended = i * INTERVAL_US;
            long sent = Math.max(now, intended);     // waits for the previous response: sends late after a stall
            long end = serve(sent);
            naive.recordValue(end - sent);
            corrected.recordValue(end - intended);
            withInterval.recordValueWithExpectedInterval(end - sent, INTERVAL_US);
            now = end;
        }

        print("naive (from actual send)", naive);
        print("corrected (from intended send)", corrected);
        print("naive + recordValueWithExpectedInterval", withInterval);
        // naive                                    p90 0.1 ms   p99   0.1 ms  max 200.2 ms   (one slow sample)
        // corrected                                p90 20.1 ms  p99 182.1 ms  max 200.2 ms
        // naive + recordValueWithExpectedInterval  p99 179.2 ms, with 199 samples added
    }
}
