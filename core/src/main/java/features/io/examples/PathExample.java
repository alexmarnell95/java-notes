package features.io.examples;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Path (a name) and Files (the operations). A Path is just text about a location: building one never touches
 * the disk, and the file doesn't have to exist.
 */
public final class PathExample {

    public static void main(String[] args) throws IOException {
        Path base = Path.of("data", "reports");                           // joined with the right separator
        Path p = base.resolve("2026").resolve("jan.csv");                 // go down
        System.out.println(p.getFileName() + " in " + p.getParent().getFileName()); // jan.csv in 2026
        System.out.println(base.relativize(p).getNameCount());            // 2: from base to p is 2026/jan.csv
        System.out.println(Path.of("a/./b/../c").normalize().equals(Path.of("a/c"))); // true: removes . and ..
        System.out.println(p.isAbsolute() + " " + p.toAbsolutePath().isAbsolute()); // false true: from the working directory

        Path tmp = Files.createTempDirectory("example");
        Path dir = Files.createDirectories(tmp.resolve("a/b"));           // creates parents too
        Path file = Files.writeString(dir.resolve("x.txt"), "new");
        Path copy = Files.copy(file, dir.resolve("y.txt"));
        try {
            Files.copy(file, copy);                                       // it's there now
        } catch (FileAlreadyExistsException e) {
            System.out.println("already exists");                         // already exists
        }
        Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);      // overwrite it
        Path moved = Files.move(copy, tmp.resolve("z.txt"));
        System.out.println(Files.exists(copy) + " " + Files.exists(moved) + " " + Files.isDirectory(dir)); // false true true

        Files.delete(moved);                                              // a directory must be empty to delete it
        Files.delete(file);
        Files.delete(dir);
        Files.delete(dir.getParent());
        Files.delete(tmp);
        System.out.println(Files.deleteIfExists(tmp));                    // false: delete would throw NoSuchFileException
    }
}
