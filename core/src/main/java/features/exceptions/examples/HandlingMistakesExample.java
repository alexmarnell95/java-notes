package features.exceptions.examples;

import java.util.List;
import java.util.Map;

/**
 * Common mistakes, and a version that avoids them:
 * - catch (Exception e): also hides bugs such as NullPointerException. Catch the exact type you expect.
 * - Printing and carrying on: the caller can't tell anything went wrong.
 * - Returning null: the failure shows up later, somewhere else, as a NullPointerException.
 * - An empty catch block: the worst of all.
 * - No context in the message: say WHICH setting, and what its value was.
 */
public final class HandlingMistakesExample {

    /** Bad: every mistake above. Missing, misspelt and invalid all look the same: null. */
    static Double badDiscount(Map<String, String> settings) {
        try {
            return Double.parseDouble(settings.get("discount"));
        } catch (Exception e) {
            return null;
        }
    }

    /** Good: a primitive result, a clear message for each problem, and the cause is kept. */
    static double discount(Map<String, String> settings) {
        String text = settings.get("discount");
        if (text == null) {
            throw new IllegalStateException("setting 'discount' is missing");
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("setting 'discount' must be a number, was '" + text + "'", e);
        }
    }

    public static void main(String[] args) {
        System.out.println(badDiscount(Map.of("discount", "lots")));   // null: why? no idea
        System.out.println(discount(Map.of("discount", "0.2")));       // 0.2
        for (Map<String, String> bad : List.of(Map.of("discount", "lots"), Map.<String, String>of())) {
            try {
                discount(bad);
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
            }
        }
        // setting 'discount' must be a number, was 'lots'
        // setting 'discount' is missing
    }
}
