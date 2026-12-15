package junit.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import support.TestRunner;

/**
 * Grouping tests by situation with @Nested and @DisplayName.
 */
@DisplayName("A list")
public final class NestedTestExample {

    private List<String> list;

    @BeforeEach
    void create() {
        list = new ArrayList<>();
    }

    @Test
    @DisplayName("starts empty")
    void startsEmpty() {
        assertTrue(list.isEmpty());
    }

    @Nested
    @DisplayName("with one element")
    final class WithOneElement {
        @BeforeEach
        void add() {
            list.add("x");                        // runs after the outer @BeforeEach
        }

        @Test
        @DisplayName("has size 1")
        void sizeOne() {
            assertEquals(1, list.size());
        }
    }

    public static void main(String[] args) {
        TestRunner.run(NestedTestExample.class);
    }
}
