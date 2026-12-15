package hdrhistogram.questions.answers;

import org.HdrHistogram.Histogram;

/**
 * Q2: Range, precision and memory.
 *
 * new Histogram(highestTrackableValue, numberOfSignificantValueDigits):
 * - highestTrackableValue: the largest value it can record (recording more throws
 *   ArrayIndexOutOfBoundsException). The lowest is 1. Use the Histogram(digits) constructor to let it
 *   AUTO-RESIZE instead (it allocates when it grows, so avoid that on a hot path).
 * - numberOfSignificantValueDigits (0 to 5): the precision. With 3 digits, every value is stored to
 *   within 0.1% (1 part in 1,000), whether it's 1,234 ns or 1,234,000,000 ns. Values are grouped into
 *   buckets that get wider as the values get bigger, so the RELATIVE error is the same everywhere.
 *   That's what "high dynamic range" means.
 *
 * Memory depends ONLY on the range and the precision, never on how many values you record. Recording a
 * billion values just increments counters. 3 digits over a 1-hour range in nanoseconds is a few hundred
 * KB. 2 digits uses about 7 times less.
 *
 * outputPercentileDistribution(out, scale) prints the full table: value, percentile, count, and
 * 1/(1-percentile). It can be plotted with the HdrHistogram plotter web page.
 *
 * Remember:
 * - 2 or 3 significant digits is plenty for latency. 3 is the common choice.
 * - Set highestTrackableValue above the worst case you could see (e.g. an hour, or a minute, in ns).
 * - A value is reported as its bucket's range: getValueAtPercentile returns the bucket's highest
 *   equivalent value.
 */
public final class Q2 {

    public static void main(String[] args) {
        long hourInNanos = 3_600_000_000_000L;
        for (int digits : new int[] {2, 3}) {
            Histogram h = new Histogram(hourInNanos, digits);
            long value = 123_456_789;
            h.recordValue(value);
            System.out.printf("%d digits: %,d is stored as the range %,d..%,d, footprint %,d bytes%n",
                    digits, value, h.lowestEquivalentValue(value), h.highestEquivalentValue(value),
                    h.getEstimatedFootprintInBytes());
        }
        // 2 digits: 123,456,789 is stored as the range 123,207,680..123,731,967 (within 1%), footprint 37,376 bytes
        // 3 digits: 123,456,789 is stored as the range 123,404,288..123,469,823 (within 0.1%), footprint 270,848 bytes

        Histogram h = new Histogram(hourInNanos, 3);
        long before = h.getEstimatedFootprintInBytes();
        for (long i = 1; i <= 1_000_000; i++) {
            h.recordValue(1_000 + (i % 5_000) * 10);             // 10 µs .. 60 µs in ns
        }
        System.out.printf("footprint before %,d bytes, after a million values %,d bytes%n", before, h.getEstimatedFootprintInBytes());
        // the same: 270,848 bytes

        Histogram autoResize = new Histogram(3);
        autoResize.recordValue(5_000_000_000_000L);              // grows as needed
        System.out.printf("auto-resizing histogram now tracks up to %,d%n", autoResize.getHighestTrackableValue());

        System.out.println("full distribution (in microseconds):");
        h.outputPercentileDistribution(System.out, 5, 1_000.0);  // 5 lines per halving, values / 1,000
    }
}
