package features.modernjava.examples;

/**
 * Records: immutable data classes with a compact constructor for validation.
 */
public final class RecordExample {

    record Range(int start, int end) {
        Range {                                          // compact constructor
            if (start > end) {
                throw new IllegalArgumentException(start + " > " + end);
            }
        }

        int length() {                                   // extra methods are fine
            return end - start;
        }

        static Range of(int start, int end) {            // static factory
            return new Range(start, end);
        }
    }

    public static void main(String[] args) {
        Range r = Range.of(2, 7);
        System.out.println(r + " length " + r.length() + ", start " + r.start()); // Range[start=2, end=7] ...
        System.out.println(r.equals(new Range(2, 7)));   // true
    }
}
