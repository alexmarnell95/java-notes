package jackson.questions.answers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Q7: Putting it together: a small JSON file store.
 *
 * mapper.writeValue(file, object) and mapper.readValue(file, type) read and write files directly.
 * The store:
 * - returns an EMPTY list when the file doesn't exist yet (the first run)
 * - writes to a temporary file, then MOVES it over the old one. A crash halfway through writing then
 *   can't leave a half-written, corrupt file (see io).
 * - turns invalid JSON into a clear error that names the file
 *
 * Jackson 3 throws JacksonException (a RuntimeException), with subclasses such as
 * StreamReadException (broken JSON syntax) and MismatchedInputException (valid JSON, wrong shape).
 * Its message includes the line and column of the problem.
 *
 * Remember:
 * - Catch JacksonException where you can do something useful (report which file is broken).
 *   You don't have to declare it.
 * - Write to a temp file and move it into place, so a save is all or nothing.
 * - Records + a TypeReference + one shared mapper are all you need for simple persistence.
 */
public final class Q7 {

    record Task(String title, boolean done, LocalDate due) {
    }

    static final class TaskStore {
        private static final JsonMapper MAPPER = JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();
        private static final TypeReference<List<Task>> TASKS = new TypeReference<>() { };
        private final Path file;

        TaskStore(Path file) {
            this.file = file;
        }

        List<Task> load() {
            if (!Files.exists(file)) {
                return new ArrayList<>();
            }
            try {
                return new ArrayList<>(MAPPER.readValue(file, TASKS));
            } catch (JacksonException e) {
                throw new IllegalStateException("corrupt task file " + file.getFileName() + ": " + e.getOriginalMessage(), e);
            }
        }

        void save(List<Task> tasks) throws IOException {
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            MAPPER.writeValue(temp, tasks);
            Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        }
    }

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("jackson-q7");
        TaskStore store = new TaskStore(dir.resolve("tasks.json"));

        List<Task> tasks = store.load();
        System.out.println("first run: " + tasks);                           // []
        tasks.add(new Task("learn Jackson", false, LocalDate.of(2026, 12, 20)));
        tasks.add(new Task("learn Spring", true, null));
        store.save(tasks);

        System.out.println(Files.readString(dir.resolve("tasks.json")));
        System.out.println("loaded: " + store.load().size() + " tasks, first due " + store.load().get(0).due());

        Files.writeString(dir.resolve("tasks.json"), "[ {\"title\": \"broken\", ");   // simulate a corrupt file
        try {
            store.load();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage().lines().findFirst().orElse(""));
            System.out.println("cause: " + e.getCause().getClass().getSimpleName());
        }
    }
}
