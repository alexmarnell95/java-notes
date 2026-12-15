package junit.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import support.TestRunner;

/**
 * Q5: Exceptions, timeouts, disabling and assumptions.
 *
 * assertThrows(Type.class, () -> code) checks that the code throws that type (or a subtype), and
 * RETURNS the exception so you can check its message too.
 * assertTimeout(duration, () -> code) fails if the code takes longer. @Timeout on a test does the same
 * for the whole test method.
 * @Disabled("reason") skips a test. Always give a reason, and don't leave it for long.
 * assumeTrue(condition) ABORTS the test (doesn't fail it) when the condition is false. For example,
 * "only run on Linux" or "only when a database is available".
 *
 *   FAILED   an assertion was wrong, or an unexpected exception was thrown: a bug.
 *   SKIPPED  never run (@Disabled).
 *   ABORTED  started, but an assumption wasn't met, so the result means nothing either way.
 *
 * Remember:
 * - Check the exception's MESSAGE as well as its type. Otherwise a different bug throwing the same
 *   type would pass.
 * - Don't use try/catch + fail() for exception tests: assertThrows is clearer.
 * - Assumptions are for environment conditions, not for hiding failing tests.
 */
public final class Q5 {

    static int parseAge(String text) {
        int age = Integer.parseInt(text.trim());
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("age out of range: " + age);
        }
        return age;
    }

    @Test
    void rejectsOutOfRangeAge() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> parseAge("200"));
        assertEquals("age out of range: 200", e.getMessage());
    }

    @Test
    void rejectsNonNumbers() {
        assertThrows(NumberFormatException.class, () -> parseAge("forty"));
    }

    @Test
    void parsesQuickly() {
        int age = assertTimeout(Duration.ofMillis(100), () -> parseAge(" 42 "));   // returns the result
        assertEquals(42, age);
    }

    @Test
    @Timeout(value = 200, unit = TimeUnit.MILLISECONDS)
    void wholeTestHasATimeout() throws InterruptedException {
        Thread.sleep(10);
    }

    @Test
    @Disabled("waiting for the new age rules (ticket ABC-123)")
    void newAgeRules() {
        assertEquals(1, 2);
    }

    @Test
    void onlyOnLinux() {
        assumeTrue(System.getProperty("os.name").toLowerCase().contains("linux"), "not running on Linux");
        assertEquals("/", java.io.File.separator);
    }

    public static void main(String[] args) {
        TestRunner.run(Q5.class);
    }
}
