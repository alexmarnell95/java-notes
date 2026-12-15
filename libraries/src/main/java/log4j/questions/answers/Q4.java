package log4j.questions.answers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Q4: Logging to a rolling file.
 *
 * A RollingFile appender writes to app.log. When a TRIGGERING POLICY fires (here: the file reaches
 * 2 KB), the file is renamed to app-1.log, app-2.log... and a new app.log starts. The ROLLOVER STRATEGY
 * keeps at most 3 old files and deletes the oldest. So disk use is bounded, which matters a lot for
 * servers that run for months.
 * A ThresholdFilter on the console appender lets only WARN and above through there, while the file
 * gets everything at INFO.
 *
 * ${sys:log.dir} in the config reads a system property. Use it for paths that differ between machines.
 *
 * Remember:
 * - Production: roll by size and/or time (TimeBasedTriggeringPolicy, daily), keep a limited number of
 *   files, and consider compressing old ones (filePattern ending .gz).
 * - Different appenders can have different thresholds: everything to the file, only problems to the console.
 * - LogManager.shutdown() flushes and closes files. Log4j also registers a shutdown hook to do this at exit.
 */
public final class Q4 {

    static final Path LOG_DIR;

    static {
        try {
            LOG_DIR = Files.createTempDirectory("log4j-q4");
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
        System.setProperty("log.dir", LOG_DIR.toString());
        System.setProperty("log4j2.configurationFile", "log4j/file-log4j2.xml");
    }

    private static final Logger LOG = LogManager.getLogger(Q4.class);

    public static void main(String[] args) throws IOException {
        for (int i = 1; i <= 100; i++) {
            LOG.info("processed order {} for customer-{}", i, i % 7);
        }
        LOG.warn("disk space low (this line also goes to the console)");
        LogManager.shutdown();                                       // flush and close the file

        try (Stream<Path> files = Files.list(LOG_DIR)) {
            files.sorted().forEach(f -> {
                try {
                    System.out.printf("%-10s %,6d bytes%n", f.getFileName(), Files.size(f));
                } catch (IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
            });
        }
        System.out.println("first line of app.log: " + Files.readAllLines(LOG_DIR.resolve("app.log")).get(0));
    }
}
