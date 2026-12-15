package junit.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import support.TestRunner;

/**
 * One test, many inputs: @ParameterizedTest + @CsvSource.
 */
public final class ParameterizedTestExample {

    @ParameterizedTest(name = "{0} + {1} = {2}")
    @CsvSource({"1, 1, 2", "2, 3, 5", "-1, 1, 0", "0, 0, 0"})
    void adds(int a, int b, int expected) {
        assertEquals(expected, Math.addExact(a, b));
    }

    public static void main(String[] args) {
        TestRunner.run(ParameterizedTestExample.class);
    }
}
