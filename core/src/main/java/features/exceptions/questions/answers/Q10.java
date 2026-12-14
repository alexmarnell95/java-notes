package features.exceptions.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q10: Putting it together: parsing records.
 *
 * Remember:
 * - Put context into the exception (line number, bad input) when you throw it, because by the time it's
 *   caught that information is gone.
 * - FAIL FAST when one bad record makes the rest meaningless (e.g. a config file). COLLECT ERRORS when
 *   each record stands alone and the user wants to fix them all at once (e.g. an uploaded CSV).
 * - A small result type (records good and errors bad) is cleaner than returning null or a sentinel.
 */
public final class Q10 {

    record Person(String name, int age) {
    }

    static final class ParseException extends Exception {
        private static final long serialVersionUID = 1L;
        private final int lineNumber;

        ParseException(int lineNumber, String line, String problem, Throwable cause) {
            super("line " + lineNumber + ": " + problem + " in '" + line + "'", cause);
            this.lineNumber = lineNumber;
        }

        int lineNumber() {
            return lineNumber;
        }
    }

    record ParseResult(List<Person> people, List<ParseException> errors) {
    }

    static Person parseLine(int lineNumber, String line) throws ParseException {
        String[] parts = line.split(",");
        if (parts.length != 2) {
            throw new ParseException(lineNumber, line, "expected name,age", null);
        }
        try {
            return new Person(parts[0].trim(), Integer.parseInt(parts[1].trim()));
        } catch (NumberFormatException e) {
            throw new ParseException(lineNumber, line, "age is not a number", e);
        }
    }

    // 1. Fail fast: the first ParseException propagates to the caller
    static List<Person> parseAllOrFail(List<String> lines) throws ParseException {
        List<Person> people = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            people.add(parseLine(i + 1, lines.get(i)));
        }
        return people;
    }

    // 2. Collect errors: keep going, then report everything
    static ParseResult parseAllCollectingErrors(List<String> lines) {
        List<Person> people = new ArrayList<>();
        List<ParseException> errors = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            try {
                people.add(parseLine(i + 1, lines.get(i)));
            } catch (ParseException e) {
                errors.add(e);
            }
        }
        return new ParseResult(people, errors);
    }

    public static void main(String[] args) {
        List<String> lines = List.of("Alice,30", "Bob", "Carol,abc", "Dave,41");

        try {
            parseAllOrFail(lines);
        } catch (ParseException e) {
            System.out.println("fail fast stopped at " + e.getMessage());
        }

        ParseResult result = parseAllCollectingErrors(lines);
        System.out.println("parsed: " + result.people());
        for (ParseException error : result.errors()) {
            System.out.println("error:  " + error.getMessage()
                    + (error.getCause() != null ? " (cause: " + error.getCause().getMessage() + ")" : ""));
        }
    }
}
