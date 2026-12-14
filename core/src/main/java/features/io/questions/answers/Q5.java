package features.io.questions.answers;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Q5: Working with Path.
 *
 * A Path is just a NAME. Creating one doesn't touch the disk, and the file needn't exist. Files does
 * the actual I/O.
 *
 * Copying onto an existing file throws FileAlreadyExistsException, unless you pass
 * StandardCopyOption.REPLACE_EXISTING. move works the same way.
 *
 * Remember:
 * - Path.of("a", "b", "c") joins segments with the right separator for the OS. Never join paths with "/".
 * - resolve(child) appends. relativize(other) gives the path from one to the other. normalize()
 *   removes "." and "..". toAbsolutePath() resolves against the working directory.
 * - Files.createDirectories creates missing parents and doesn't fail if the directory already exists.
 *   createDirectory does fail.
 * - delete throws if the file is missing; deleteIfExists doesn't. Neither deletes a non-empty directory.
 */
public final class Q5 {

    public static void main(String[] args) throws IOException {
        Path base = Path.of("projects", "app");
        Path config = base.resolve("config").resolve("app.properties");
        System.out.println("resolve:      " + config);
        System.out.println("parent:       " + config.getParent());
        System.out.println("file name:    " + config.getFileName());
        System.out.println("normalize:    " + Path.of("projects", "app", "..", "lib", ".", "x.jar").normalize());
        System.out.println("relativize:   " + base.relativize(config));
        System.out.println("absolute:     " + base.toAbsolutePath().isAbsolute());

        Path tmp = Files.createTempDirectory("io-q5");
        Path nested = Files.createDirectories(tmp.resolve("a").resolve("b"));
        Path original = Files.writeString(nested.resolve("data.txt"), "v1");
        Path copy = Files.copy(original, nested.resolve("copy.txt"));
        try {
            Files.copy(original, copy);
        } catch (FileAlreadyExistsException e) {
            System.out.println("copy onto existing file: FileAlreadyExistsException");
        }
        Files.copy(original, copy, StandardCopyOption.REPLACE_EXISTING);
        Path moved = Files.move(copy, tmp.resolve("moved.txt"));
        System.out.println("moved exists: " + Files.exists(moved) + ", copy exists: " + Files.exists(copy));

        Files.delete(moved);
        Files.delete(original);
        Files.delete(nested);
        Files.delete(nested.getParent());
        Files.delete(tmp);
    }
}
