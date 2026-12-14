package features.jvm.questions.answers;

import java.util.List;

/**
 * Q5: Heap and stack sizing flags.
 *
 *   -Xms<size>                  initial heap, e.g. -Xms512m
 *   -Xmx<size>                  maximum heap, e.g. -Xmx4g
 *   -XX:MaxRAMPercentage=75     max heap as a % of the memory the JVM can see (the container limit if
 *                               it's in a container)
 *   -Xss<size>                  stack size PER THREAD, e.g. -Xss512k
 *   -XX:MaxMetaspaceSize=256m   limit metaspace (unlimited by default)
 *   -XX:MaxDirectMemorySize=1g  limit direct ByteBuffers
 *
 * Containers: the JVM detects the container's memory limit, and MaxRAMPercentage scales with it, so
 * the same image works with 1 GB or 8 GB limits. A hard-coded -Xmx has to be changed alongside the
 * container limit. The default is only 25% of RAM, which wastes most of a container's memory.
 *
 * -Xms = -Xmx on servers: the heap is reserved up front and never resized, so there are no GCs or
 * pauses caused by growing it, the footprint is predictable, and any memory shortage shows up at
 * startup rather than under load. Add -XX:+AlwaysPreTouch to also touch every page up front.
 *
 * Remember:
 * - Leave room OUTSIDE the heap for metaspace, thread stacks, code cache and direct memory. A common
 *   starting point is a heap of 50-75% of the container's memory.
 * - A bigger -Xss allows deeper recursion, but costs memory for every thread.
 * - Print the effective flags with: java -XX:+PrintFlagsFinal -version, or jcmd <pid> VM.flags (Q10).
 */
public final class Q5 {

    public static final class Report {
        public static void main(String[] args) {
            long maxMb = Runtime.getRuntime().maxMemory() / (1024 * 1024);
            long totalMb = Runtime.getRuntime().totalMemory() / (1024 * 1024);
            System.out.println("max heap " + maxMb + " MB, current heap " + totalMb + " MB, recursion depth " + depth());
        }

        private static int depth() {
            int[] d = {0};
            try {
                dive(d);
            } catch (StackOverflowError e) {
                // expected
            }
            return d[0];
        }

        private static void dive(int[] d) {
            d[0]++;
            dive(d);
        }
    }

    public static void main(String[] args) {
        List<List<String>> configs = List.of(
                List.of("-Xmx64m"),
                List.of("-Xms256m", "-Xmx256m"),
                List.of("-XX:MaxRAMPercentage=10"),
                List.of("-Xmx64m", "-Xss256k"),
                List.of("-Xmx64m", "-Xss4m"));
        for (List<String> flags : configs) {
            Q4.runJava(flags, Report.class).forEach(line -> System.out.printf("%-30s %s%n", String.join(" ", flags), line));
        }
    }
}
