package features.io.questions.answers;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Q6: Walking a directory tree.
 *
 * Files.list = direct children only. Files.walk = everything below, at every depth (depth-first, with
 * the directory itself first). Both return streams holding open handles, so close them.
 *
 * A directory must be EMPTY before it can be deleted. walk() lists a directory BEFORE its contents, so
 * sort in reverse order (deepest paths first) and the files go before the folders that contain them.
 *
 * Remember:
 * - try (Stream<Path> paths = Files.walk(root)) { ... }
 * - Files.walk(root, maxDepth) limits the depth. Files.find(root, depth, (path, attrs) -> ...) filters
 *   using file attributes.
 * - Lambdas can't throw checked IOException. Wrap it in UncheckedIOException inside the stream.
 */
public final class Q6 {

    static long size(Path p) {
        try {
            return Files.size(p);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("io-q6");
        Files.createDirectories(root.resolve("docs/drafts"));
        Files.writeString(root.resolve("readme.txt"), "hello");
        Files.writeString(root.resolve("docs/guide.txt"), "a longer guide");
        Files.writeString(root.resolve("docs/drafts/idea.txt"), "idea");
        Files.writeString(root.resolve("docs/image.png"), "not really a png");

        try (Stream<Path> children = Files.list(root)) {
            System.out.println("direct children: " + children.map(p -> p.getFileName().toString()).sorted().toList());
        }

        try (Stream<Path> all = Files.walk(root)) {
            List<Path> txt = all.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".txt")).toList();
            long total = txt.stream().mapToLong(Q6::size).sum();
            System.out.println(txt.size() + " .txt files, " + total + " bytes");
        }

        try (Stream<Path> all = Files.walk(root)) {
            all.sorted(Comparator.reverseOrder()).forEach(p -> {    // deepest first
                try {
                    Files.delete(p);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        }
        System.out.println("deleted: " + !Files.exists(root));
    }
}
