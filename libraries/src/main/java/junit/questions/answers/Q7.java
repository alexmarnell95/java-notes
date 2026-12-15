package junit.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.TestRunner;

/**
 * Q7: Testing file code with @TempDir.
 *
 * @TempDir injects a fresh, empty temporary directory (as a field or a test parameter). JUnit DELETES
 * it after the test. Every test starts clean, tests don't interfere with each other, and nothing is
 * left on disk.
 *
 * Remember:
 * - Never write test files into the project folder or a fixed path like C:/temp. Use @TempDir.
 * - Make classes take a Path (rather than building one from a hard-coded name), so tests can point them
 *   at the temp directory: the same "inject the dependency" idea as Q6.
 */
public final class Q7 {

    static final class NameStore {
        private final Path file;

        NameStore(Path file) {
            this.file = file;
        }

        void save(List<String> names) {
            try {
                Files.write(file, names);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        List<String> load() {
            try {
                return Files.exists(file) ? Files.readAllLines(file) : List.of();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    @TempDir
    Path tempDir;

    @Test
    void savesAndLoads() {
        NameStore store = new NameStore(tempDir.resolve("names.txt"));
        store.save(List.of("Alice", "Bob"));
        assertEquals(List.of("Alice", "Bob"), store.load());
        assertTrue(Files.exists(tempDir.resolve("names.txt")));
    }

    @Test
    void startsEmpty() {
        assertFalse(Files.exists(tempDir.resolve("names.txt")));    // a fresh directory: nothing from the other test
        assertEquals(List.of(), new NameStore(tempDir.resolve("names.txt")).load());
    }

    public static void main(String[] args) {
        TestRunner.run(Q7.class);
    }
}
