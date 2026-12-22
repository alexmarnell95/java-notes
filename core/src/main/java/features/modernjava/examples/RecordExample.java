package features.modernjava.examples;

/**
 * Records: immutable data classes with a compact constructor for validation.
 *
 * A record can have methods, static fields and factories, extra constructors, and can implement interfaces.
 * It can't extend a class (it already extends Record), be extended (it's final), or have extra instance
 * fields or setters.
 */
public final class RecordExample {

    record Distance(double metres) implements Comparable<Distance> {
        static final double METRES_PER_MILE = 1609.344;  // static fields are fine

        Distance {                                       // compact constructor: no parameter list, no assignments
            if (metres < 0) {
                throw new IllegalArgumentException("negative distance: " + metres);
            }
        }

        static Distance ofMiles(double miles) {          // static factory: another way to create one
            return new Distance(miles * METRES_PER_MILE);
        }

        double miles() {                                 // extra methods are fine
            return metres / METRES_PER_MILE;
        }

        @Override
        public int compareTo(Distance other) {
            return Double.compare(metres, other.metres);
        }
    }

    public static void main(String[] args) {
        Distance run = new Distance(5_000);
        Distance walk = Distance.ofMiles(2);
        System.out.println(run + " " + walk.metres());   // Distance[metres=5000.0] 3218.688
        System.out.println(walk.miles());                // 2.0
        System.out.println(run.compareTo(walk) > 0);     // true: run is longer
        System.out.println(run.equals(new Distance(5_000))); // true
        try {
            new Distance(-1);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());          // negative distance: -1.0
        }
    }
}
