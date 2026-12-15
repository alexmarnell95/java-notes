package features.falsesharing.examples;

/**
 * Class-hierarchy padding: superclass fields always come first, so `value` has 56 bytes of padding on
 * each side, and no other hot field can share its cache line.
 */
public final class PaddedCounterExample {

    static class LeftPadding {
        long p1, p2, p3, p4, p5, p6, p7;
    }

    static class Value extends LeftPadding {
        volatile long value;
    }

    static final class PaddedCounter extends Value {
        long p9, p10, p11, p12, p13, p14, p15;

        void increment() {
            value = value + 1;          // single writer only
        }
    }

    public static void main(String[] args) {
        PaddedCounter counter = new PaddedCounter();
        counter.increment();
        System.out.println(counter.value);   // 1
    }
}
