package junit.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import support.TestRunner;

/**
 * The basics: @Test, @BeforeEach, assertEquals, assertThrows.
 */
public final class BasicTestExample {

    private StringBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new StringBuilder("abc");           // a fresh object for every test
    }

    @Test
    void reverses() {
        assertEquals("cba", builder.reverse().toString());   // expected first, actual second
    }

    @Test
    void charAtOutOfRangeThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> builder.charAt(10));
    }

    public static void main(String[] args) {
        TestRunner.run(BasicTestExample.class);
    }
}
