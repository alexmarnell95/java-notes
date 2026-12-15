package junit.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import support.TestRunner;

/**
 * Q3: Test lifecycle, @DisplayName and @Nested.
 *
 *   @BeforeAll   once, before any test in the class (must be static). Expensive shared setup.
 *   @BeforeEach  before EVERY test. Fresh objects for each test.
 *   @AfterEach   after every test. Clean-up.
 *   @AfterAll    once, at the end (static).
 *
 * JUnit creates a NEW INSTANCE of the test class for EVERY test method, so instance fields can't leak
 * state from one test into another. Tests must never depend on the order they run in.
 *
 * @Nested: an inner (non-static) class groups the tests for one situation, and inherits the outer
 * class's @BeforeEach. Together with @DisplayName, the report reads like a specification:
 * "A stack > when empty > pop throws".
 *
 * Remember:
 * - A new instance per test: use @BeforeEach for setup, and keep tests independent.
 * - @BeforeAll/@AfterAll are static (unless you use @TestInstance(PER_CLASS)).
 * - @Nested + @DisplayName = readable, grouped test reports.
 */
@DisplayName("A stack")
public final class Q3 {

    private Deque<String> stack;
    private static int instances;

    @BeforeAll
    static void beforeAll() {
        System.out.println("    @BeforeAll (once)");
    }

    @BeforeEach
    void createStack() {
        instances++;
        stack = new ArrayDeque<>();
        System.out.println("    @BeforeEach: new test instance #" + instances);
    }

    @AfterEach
    void afterEach() {
        System.out.println("    @AfterEach");
    }

    @AfterAll
    static void afterAll() {
        System.out.println("    @AfterAll (once): " + instances + " instances were created");
    }

    @Test
    @DisplayName("is empty when created")
    void isEmptyWhenCreated() {
        assertTrue(stack.isEmpty());
    }

    @Nested
    @DisplayName("when empty")
    final class WhenEmpty {
        @Test
        @DisplayName("pop throws NoSuchElementException")
        void popThrows() {
            assertThrows(NoSuchElementException.class, () -> stack.pop());
        }
    }

    @Nested
    @DisplayName("after pushing an element")
    final class AfterPushing {
        @BeforeEach
        void push() {
            stack.push("a");                     // runs after the outer @BeforeEach
        }

        @Test
        @DisplayName("has size 1")
        void hasSizeOne() {
            assertEquals(1, stack.size());
        }

        @Test
        @DisplayName("pop returns that element")
        void popReturnsIt() {
            assertEquals("a", stack.pop());
        }
    }

    public static void main(String[] args) {
        TestRunner.run(Q3.class);
    }
}
