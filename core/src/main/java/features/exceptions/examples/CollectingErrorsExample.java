package features.exceptions.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * Two ways to process a batch when some items are bad:
 * - FAIL FAST: throw at the first bad item. Good when a partial result is useless.
 * - COLLECT ERRORS: keep going, and return the good results and the errors together. Good for imports, where
 *   the user wants to see every problem at once.
 *
 * Both share one method that handles a single item, and reports where it was.
 */
public final class CollectingErrorsExample {

    static final class BadReadingException extends Exception {
        private static final long serialVersionUID = 1L;
        private final int row;

        BadReadingException(int row, String text, Throwable cause) {
            super("row " + row + ": bad reading '" + text + "'", cause);
            this.row = row;
        }

        int row() {
            return row;
        }
    }

    record Result(List<Double> readings, List<BadReadingException> errors) {
    }

    static double parse(int row, String text) throws BadReadingException {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new BadReadingException(row, text, e);
        }
    }

    static List<Double> failFast(List<String> rows) throws BadReadingException {
        List<Double> readings = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            readings.add(parse(i + 1, rows.get(i)));          // an exception leaves the method here
        }
        return readings;
    }

    static Result collectErrors(List<String> rows) {
        List<Double> readings = new ArrayList<>();
        List<BadReadingException> errors = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            try {                                             // the try is INSIDE the loop: one bad row doesn't stop it
                readings.add(parse(i + 1, rows.get(i)));
            } catch (BadReadingException e) {
                errors.add(e);
            }
        }
        return new Result(readings, errors);
    }

    public static void main(String[] args) {
        List<String> rows = List.of("1.5", "warm", "2.5", "?");
        try {
            failFast(rows);
        } catch (BadReadingException e) {
            System.out.println("stopped at " + e.getMessage());  // stopped at row 2: bad reading 'warm'
        }
        Result result = collectErrors(rows);
        System.out.println(result.readings());                   // [1.5, 2.5]
        for (BadReadingException e : result.errors()) {
            System.out.println(e.row() + " -> " + e.getMessage());
        }
        // 2 -> row 2: bad reading 'warm'
        // 4 -> row 4: bad reading '?'
    }
}
