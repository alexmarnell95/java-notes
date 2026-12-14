package features.io.questions.answers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Q10: Putting it together: a CSV report.
 *
 * Remember:
 * - Stream the input line by line (BufferedReader), so the file size doesn't matter.
 * - Report bad lines with their line number and carry on (exceptions Q10), instead of failing the
 *   whole file.
 * - Use BigDecimal for money read from text. It keeps "0.10" exact, where a double wouldn't.
 * - Real CSV has quoted fields containing commas. For anything beyond simple files, use a library
 *   (e.g. Jackson's CSV module or Apache Commons CSV) rather than split(",").
 */
public final class Q10 {

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("io-q10");
        Path input = dir.resolve("transactions.csv");
        Path report = dir.resolve("report.csv");
        try {
            Files.write(input, List.of(
                    "date,account,amount",
                    "2026-01-01,ACC-2,100.50",
                    "2026-01-02,ACC-1,20.10",
                    "2026-01-02,ACC-2,-30.25",
                    "2026-01-03,ACC-3,oops",
                    "2026-01-04,ACC-1,0.20"));

            Map<String, BigDecimal> totals = new TreeMap<>();         // sorted by account
            try (BufferedReader reader = Files.newBufferedReader(input, StandardCharsets.UTF_8)) {
                reader.readLine();                                    // skip the header
                String line;
                int lineNumber = 1;
                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    String[] fields = line.split(",");
                    try {
                        totals.merge(fields[1], new BigDecimal(fields[2]), BigDecimal::add);
                    } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                        System.out.println("warning: skipping line " + lineNumber + ": " + line);
                    }
                }
            }

            try (BufferedWriter writer = Files.newBufferedWriter(report, StandardCharsets.UTF_8)) {
                writer.write("account,total");
                writer.newLine();
                for (Map.Entry<String, BigDecimal> e : totals.entrySet()) {
                    writer.write(e.getKey() + "," + e.getValue());
                    writer.newLine();
                }
            }
            System.out.print(Files.readString(report));
        } finally {
            Files.deleteIfExists(input);
            Files.deleteIfExists(report);
            Files.deleteIfExists(dir);
        }
    }
}
