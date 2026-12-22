package features.io.examples;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

/**
 * Read a CSV, add up a column per key, survive bad lines, and write a summary.
 *
 * Money uses BigDecimal: double can't hold most decimals exactly. Create it from a String, never from a double,
 * and add with add(), which returns a NEW BigDecimal.
 */
public final class CsvReportExample {

    public static void main(String[] args) throws IOException {
        System.out.println(0.1 + 0.2);                                        // 0.30000000000000004
        System.out.println(new BigDecimal("0.1").add(new BigDecimal("0.2"))); // 0.3

        Path dir = Files.createTempDirectory("example");
        Path input = Files.writeString(dir.resolve("mileage.csv"), """
                driver,cost
                Zoe,10.10
                Adam,3.05
                Zoe,none
                Zoe,0.20
                """);
        Path output = dir.resolve("totals.csv");

        Map<String, BigDecimal> totals = new TreeMap<>();                     // sorted by driver
        try (BufferedReader reader = Files.newBufferedReader(input)) {
            reader.readLine();                                                // skip the header
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    String[] parts = line.split(",");
                    totals.merge(parts[0], new BigDecimal(parts[1]), BigDecimal::add);
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) { // not a number, or a missing column
                    System.out.println("skipped line " + lineNumber + ": " + line); // skipped line 4: Zoe,none
                }
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(output)) {
            writer.write("driver,total");
            writer.newLine();
            for (Map.Entry<String, BigDecimal> entry : totals.entrySet()) {
                writer.write(entry.getKey() + "," + entry.getValue());
                writer.newLine();
            }
        }
        System.out.println(Files.readAllLines(output));                       // [driver,total, Adam,3.05, Zoe,10.30]
        Files.delete(input);
        Files.delete(output);
        Files.delete(dir);
    }
}
