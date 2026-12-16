package features.keywords.questions.answers;

/**
 * Q1: Static or instance?
 *
 * Ask of each member: "does it depend on ONE particular object?"
 *   absoluteZeroCelsius   the same for every temperature, never changes -> static final (a constant):
 *                         ABSOLUTE_ZERO_CELSIUS
 *   instancesCreated      a count of ALL temperatures -> static (an instance field would give every
 *                         object its own counter, each stuck at 1). It's mutable static state, so see Q3.
 *   celsius               this temperature's value -> instance, and final (it never changes)
 *   toFahrenheit()        uses this.celsius -> instance
 *   isBelowFreezing()     uses this.celsius -> instance
 *   celsiusToFahrenheit() only uses its parameter -> static (a pure helper; toFahrenheit can reuse it)
 *   fromFahrenheit()      creates a new Temperature, needs no existing one -> static factory. As an
 *                         instance method you'd need a Temperature to make a Temperature.
 *
 * Remember:
 * - Uses instance fields -> instance method. Uses only its parameters -> can be static.
 * - Constants: static final, UPPER_CASE. Factories: static.
 * - Static fields are shared by ALL instances: one copy for the class.
 */
public final class Q1 {

    static final class Temperature {
        static final double ABSOLUTE_ZERO_CELSIUS = -273.15;
        private static int instancesCreated;

        private final double celsius;

        Temperature(double celsius) {
            if (celsius < ABSOLUTE_ZERO_CELSIUS) {
                throw new IllegalArgumentException("below absolute zero: " + celsius);
            }
            this.celsius = celsius;
            instancesCreated++;
        }

        static double celsiusToFahrenheit(double celsius) {
            return celsius * 9 / 5 + 32;
        }

        static Temperature fromFahrenheit(double fahrenheit) {
            return new Temperature((fahrenheit - 32) * 5 / 9);
        }

        static int instancesCreated() {
            return instancesCreated;
        }

        double toFahrenheit() {
            return celsiusToFahrenheit(celsius);
        }

        boolean isBelowFreezing() {
            return celsius < 0;
        }
    }

    /** What happens if the counter is an instance field. */
    static final class BrokenCounter {
        int instancesCreated;

        BrokenCounter() {
            instancesCreated++;                       // increments THIS object's own counter
        }
    }

    public static void main(String[] args) {
        Temperature body = new Temperature(37);
        Temperature cold = Temperature.fromFahrenheit(14);
        System.out.println("37 C = " + body.toFahrenheit() + " F; 14 F below freezing? " + cold.isBelowFreezing());
        System.out.println("100 C = " + Temperature.celsiusToFahrenheit(100) + " F, no object needed");
        System.out.println("static counter: " + Temperature.instancesCreated());

        BrokenCounter a = new BrokenCounter();
        BrokenCounter b = new BrokenCounter();
        System.out.println("instance counters: " + a.instancesCreated + " and " + b.instancesCreated);
        // 37 C = 98.6 F; 14 F below freezing? true
        // 100 C = 212.0 F, no object needed
        // static counter: 2
        // instance counters: 1 and 1       <- each object counted only itself
    }
}
