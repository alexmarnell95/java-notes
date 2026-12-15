package chroniclemap.questions.answers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import net.openhft.chronicle.map.ChronicleMap;
import net.openhft.chronicle.map.ChronicleMapBuilder;
import support.JvmFlags;

/**
 * Q2: Persisting a map and sharing it between processes.
 *
 * createPersistedTo(file) memory-maps the file: the map's data IS the file's contents. Any process
 * that opens the same file with the same configuration maps the same memory, so a put() in one process
 * is visible to get() in another straight away, with no network and no copying between processes.
 * This is commonly used to share reference data or state between services on one machine.
 *
 * Here the two map instances are in one JVM, but they behave exactly as two processes would: each has
 * its own mapping of the file.
 *
 * Closing and reopening: the data stays in the file. The OS writes the mapped pages to disk in the
 * background (and when the map is closed). If a process CRASHES while writing, the file may need
 * repair: recoverPersistedTo(file, true).
 *
 * Remember:
 * - createPersistedTo(file): created if missing, opened if present. All processes must use the same
 *   key/value types and sizing.
 * - Writes are visible to other processes immediately (shared memory), and survive restarts.
 * - After a crash, open with recoverPersistedTo(file, true).
 * - On Windows, Chronicle logs a WARN that file locking isn't supported. It only matters for the recover
 *   methods: never run those while another process has the file open.
 */
public final class Q2 {

    static ChronicleMapBuilder<String, Long> prices() {
        return ChronicleMap.of(String.class, Long.class).name("prices").entries(1_000).averageKey("VOD.L");
    }

    public static void main(String[] args) throws IOException {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, Q2.class, args)) {
            return;
        }
        File file = Files.createTempDirectory("chronicle-map-q2").resolve("prices.dat").toFile();

        try (ChronicleMap<String, Long> writer = prices().createPersistedTo(file);
             ChronicleMap<String, Long> reader = prices().createPersistedTo(file)) {      // "another process"
            writer.put("VOD.L", 7_215L);
            writer.put("BARC.L", 15_540L);
            System.out.println("reader sees VOD.L = " + reader.get("VOD.L") + ", size " + reader.size());   // 7215, size 2

            reader.put("AZN.L", 1_042_000L);                       // and the other way round
            System.out.println("writer sees AZN.L = " + writer.get("AZN.L"));                                 // 1042000
        }
        System.out.printf("file %s: %,d bytes%n", file.getName(), file.length());

        try (ChronicleMap<String, Long> reopened = prices().createPersistedTo(file)) {   // e.g. after a restart
            System.out.println("after reopening: " + reopened.size() + " entries, BARC.L = " + reopened.get("BARC.L"));   // 3 entries, BARC.L = 15540
        }
    }
}
