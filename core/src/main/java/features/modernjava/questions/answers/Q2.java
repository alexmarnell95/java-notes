package features.modernjava.questions.answers;

/**
 * Q2: Records.
 *
 * A record is a transparent, immutable data carrier. You get final fields, a constructor, accessors,
 * equals, hashCode and toString from the component list (see also equalshashcode Q6).
 *
 * What a record CAN'T do:
 * - extend another class (it already extends java.lang.Record). It CAN implement interfaces.
 * - be extended (records are implicitly final)
 * - declare extra INSTANCE fields beyond its components (static fields are fine)
 * - have setters, because the fields are final
 *
 * Remember:
 * - A compact constructor (no parameter list) is for VALIDATION and NORMALISATION. The fields are
 *   assigned automatically after it runs, and you can reassign the parameters before then
 *   (e.g. name = name.trim()).
 * - Static factory methods (of, ofFahrenheit, parse) are a good way to offer other ways of constructing one.
 * - Records are ideal for DTOs, map keys, multiple return values and the cases of a sealed type (Q6).
 */
public final class Q2 {

    record Temperature(double celsius) implements Comparable<Temperature> {
        static final double ABSOLUTE_ZERO = -273.15;

        Temperature {
            if (celsius < ABSOLUTE_ZERO) {
                throw new IllegalArgumentException("below absolute zero: " + celsius);
            }
        }

        static Temperature ofFahrenheit(double fahrenheit) {
            return new Temperature((fahrenheit - 32) * 5 / 9);
        }

        double fahrenheit() {
            return celsius * 9 / 5 + 32;
        }

        @Override
        public int compareTo(Temperature other) {
            return Double.compare(celsius, other.celsius);
        }
    }

    public static void main(String[] args) {
        Temperature body = new Temperature(37);
        Temperature boiling = Temperature.ofFahrenheit(212);
        System.out.println(body + " = " + body.fahrenheit() + "F");
        System.out.println(boiling + ", hotter than body: " + (boiling.compareTo(body) > 0));
        try {
            new Temperature(-300);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
