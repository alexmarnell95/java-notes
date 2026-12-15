package features.falsesharing.questions.answers;

import org.openjdk.jol.info.ClassLayout;

/**
 * Q2: Padding fields, and why the JVM makes it tricky.
 *
 * PADDING: put at least 64 bytes of unused fields on BOTH sides of a hot field, so that no other hot
 * field can share its cache line. (Many people use 128 bytes, because Intel's prefetcher fetches lines
 * in PAIRS, which causes a milder form of false sharing between neighbouring lines.)
 *
 * The problem: the JVM chooses the field layout (cpucaches Q5). Within ONE class it may group fields by
 * size and move them around, so "hot field, then seven longs" isn't guaranteed to stay in that order,
 * and padding on the left side (before the field, after the header) is impossible to write in one class.
 *
 * The CLASS-HIERARCHY TRICK (used by the Disruptor's Sequence, Agrona, JCTools): the JVM always lays out
 * a superclass's fields BEFORE a subclass's fields. So:
 *   class LeftPad            { long p01..p07; }          // 56 bytes after the header
 *   class Value extends LeftPad  { volatile long value; }
 *   class Padded extends Value   { long p11..p17; }      // 56 bytes after
 * guarantees that value has 56+ bytes of padding on both sides, whatever the JVM does inside each class.
 * JOL shows the result. Q3 has a simpler (but restricted) alternative: @Contended.
 *
 * Remember:
 * - Pad hot fields on both sides (64-128 bytes). Padding wastes memory: only for a few hot fields.
 * - Field order within a class is up to the JVM. Superclass fields always come first.
 * - Use the class-hierarchy trick (or @Contended), and CHECK the layout with JOL.
 */
public final class Q2 {

    static class LeftPad {
        long p01, p02, p03, p04, p05, p06, p07;
    }

    static class Value extends LeftPad {
        volatile long value;
    }

    static final class PaddedCounter extends Value {
        long p11, p12, p13, p14, p15, p16, p17;
    }

    static final class TwoPaddedCounters {
        final PaddedCounter a = new PaddedCounter();
        final PaddedCounter b = new PaddedCounter();
    }

    @SuppressWarnings("NonAtomicOperationOnVolatileField")
    public static void main(String[] args) throws InterruptedException {
        String layout = ClassLayout.parseClass(PaddedCounter.class).toPrintable();
        layout.lines().filter(line -> line.contains("value") || line.contains("p01") || line.contains("p17")
                || line.contains("Instance size")).forEach(System.out::println);

        for (int round = 1; round <= 3; round++) {
            Q1.TwoCounters unpadded = new Q1.TwoCounters();
            long sameLine = Q1.timeMillis(
                    () -> { for (long i = 0; i < Q1.ITERATIONS; i++) { unpadded.a++; } },
                    () -> { for (long i = 0; i < Q1.ITERATIONS; i++) { unpadded.b++; } });
            TwoPaddedCounters padded = new TwoPaddedCounters();
            long paddedMillis = Q1.timeMillis(
                    () -> { for (long i = 0; i < Q1.ITERATIONS; i++) { padded.a.value++; } },
                    () -> { for (long i = 0; i < Q1.ITERATIONS; i++) { padded.b.value++; } });
            System.out.printf("round %d: unpadded %,5d ms   padded %,5d ms%n", round, sameLine, paddedMillis);
        }
        //  16   8   long LeftPad.p01        (p01..p07 fill offsets 16-71)
        //  72   8   long Value.value        (56 bytes of padding before it...)
        // 128   8   long PaddedCounter.p17  (...and 56 after it)
        // Instance size: 136 bytes
        // round N: unpadded ~3,700-4,100 ms   padded ~520-650 ms
    }
}
