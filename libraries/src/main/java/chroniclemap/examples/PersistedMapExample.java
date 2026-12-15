package chroniclemap.examples;

import java.io.File;
import java.nio.file.Files;
import net.openhft.chronicle.map.ChronicleMap;
import support.JvmFlags;

/**
 * A map backed by a file: the data survives restarts and can be shared with other processes.
 */
public final class PersistedMapExample {

    public static void main(String[] args) throws Exception {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, PersistedMapExample.class, args)) {
            return;
        }
        File file = Files.createTempDirectory("chronicle-map").resolve("config.dat").toFile();

        try (ChronicleMap<String, String> config = ChronicleMap.of(String.class, String.class)
                .name("config").entries(100).averageKey("feature.x").averageValue("enabled")
                .createPersistedTo(file)) {
            config.put("feature.x", "enabled");
        }
        try (ChronicleMap<String, String> again = ChronicleMap.of(String.class, String.class)
                .name("config").entries(100).averageKey("feature.x").averageValue("enabled")
                .createPersistedTo(file)) {
            System.out.println(again.get("feature.x"));         // enabled: read back from the file
        }
    }
}
