package junit.questions.answers;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.opentest4j.MultipleFailuresError;
import support.TestRunner;

/**
 * Q2: Assertions.
 *
 *   assertEquals(expected, actual, "message")  equals(). The message is shown on failure.
 *   assertEquals(0.3, 0.1 + 0.2, 1e-9)        doubles need a DELTA: 0.1 + 0.2 is 0.30000000000000004
 *   assertTrue / assertFalse                   conditions
 *   assertNull / assertNotNull
 *   assertSame                                 the same object (==), not just equal
 *   assertIterableEquals                       same elements, in the same order
 *   assertAll(...)                             runs EVERY check and reports all the failures together
 *
 * Without assertAll, the first failing assertion stops the test, so you only learn about one problem
 * per run. assertAll is ideal for checking several fields of one result.
 *
 * Remember:
 * - Never compare doubles exactly. Use the delta overload.
 * - Prefer specific assertions (assertEquals over assertTrue(a.equals(b))), because the failure
 *   message then shows both values: "expected: <5> but was: <4>".
 * - Libraries such as AssertJ give fluent assertions: assertThat(list).hasSize(3).contains("a").
 */
public final class Q2 {

    record Person(String name, int age, String email) {
    }

    @Test
    void basicAssertions() {
        Person alice = new Person("Alice", 30, null);
        assertEquals("Alice", alice.name(), "name should come from the constructor");
        assertEquals(0.3, 0.1 + 0.2, 1e-9);
        assertTrue(alice.age() >= 18);
        assertFalse(alice.name().isEmpty());
        assertNull(alice.email());
        assertNotNull(alice);
        String interned = "Alice";
        assertSame(interned, alice.name());               // string literals are shared
        assertIterableEquals(List.of(1, 2, 3), List.of(1, 2, 3));
    }

    @Test
    void assertAllGroupsChecks() {
        Person bob = new Person("Bob", 25, "bob@example.com");
        assertAll("bob",
                () -> assertEquals("Bob", bob.name()),
                () -> assertEquals(25, bob.age()),
                () -> assertTrue(bob.email().endsWith("@example.com")));
    }

    @Test
    void whatAFailureLooksLike() {
        Person wrong = new Person("Carol", 17, null);
        MultipleFailuresError failure = assertThrows(MultipleFailuresError.class, () -> assertAll("carol",
                () -> assertEquals("Caroline", wrong.name()),
                () -> assertTrue(wrong.age() >= 18, "must be an adult")));
        System.out.println("    (example failure message: " + failure.getMessage().replace("\n", " | ") + ")");
    }

    public static void main(String[] args) {
        TestRunner.run(Q2.class);
    }
}
