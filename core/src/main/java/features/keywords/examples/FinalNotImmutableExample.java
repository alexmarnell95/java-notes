package features.keywords.examples;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A final field can't be pointed at something else, but the object it points at can still change. To make a
 * class truly immutable, also:
 * - copy mutable arguments on the way IN, so the caller's own list or array can't change yours
 * - don't hand out mutable fields: return an unmodifiable list, or a copy of an array (there's no such thing
 *   as an unmodifiable array)
 */
public final class FinalNotImmutableExample {

    static final class LeakyRoute {
        private final List<String> stops;
        private final double[] distances;

        LeakyRoute(List<String> stops, double[] distances) {
            this.stops = stops;                          // keeps the caller's list
            this.distances = distances;
        }

        List<String> stops() {
            return stops;                                // gives away our list
        }

        double[] distances() {
            return distances;
        }
    }

    static final class SafeRoute {
        private final List<String> stops;
        private final double[] distances;

        SafeRoute(List<String> stops, double[] distances) {
            this.stops = List.copyOf(stops);             // copy in: also unmodifiable
            this.distances = distances.clone();          // copy in
        }

        List<String> stops() {
            return stops;                                // safe: can't be changed
        }

        double[] distances() {
            return distances.clone();                    // copy out
        }
    }

    public static void main(String[] args) {
        List<String> stops = new ArrayList<>(List.of("A", "B"));
        double[] distances = {1.5, 2.5};
        LeakyRoute leaky = new LeakyRoute(stops, distances);
        SafeRoute safe = new SafeRoute(stops, distances);

        stops.add("X");                                  // 1. change what we passed in
        distances[0] = 99;
        leaky.stops().add("Y");                          // 2. change what we got back
        leaky.distances()[1] = 99;
        safe.distances()[1] = 99;                        // only changes a copy
        // leaky.stops = new ArrayList<>();              <- compile error: this is all `final` stops

        System.out.println(leaky.stops() + " " + Arrays.toString(leaky.distances())); // [A, B, X, Y] [99.0, 99.0]
        System.out.println(safe.stops() + " " + Arrays.toString(safe.distances()));   // [A, B] [1.5, 2.5]
    }
}
