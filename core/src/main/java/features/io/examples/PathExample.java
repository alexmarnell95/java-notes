package features.io.examples;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Path (a name) and Files (the operations): build paths, create directories, copy, move, delete.
 */
public final class PathExample {

    public static void main(String[] args) throws IOException {
        Path p = Path.of("data", "reports", "2026.csv");
        System.out.println(p.getFileName() + " in " + p.getParent());    // 2026.csv in data/reports

        Path tmp = Files.createTempDirectory("example");
        Path dir = Files.createDirectories(tmp.resolve("a/b"));           // creates parents too
        Path file = Files.writeString(dir.resolve("x.txt"), "x");
        Path copy = Files.copy(file, dir.resolve("y.txt"), StandardCopyOption.REPLACE_EXISTING);
        Path moved = Files.move(copy, tmp.resolve("z.txt"));
        System.out.println(Files.exists(moved) + " " + Files.isDirectory(dir) + " " + Files.size(file));

        Files.delete(moved);
        Files.delete(file);
        Files.delete(dir);
        Files.delete(dir.getParent());
        Files.delete(tmp);
    }
}
