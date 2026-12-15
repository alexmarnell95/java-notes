package features.falsesharing.questions.answers;

import java.util.List;
import jdk.internal.vm.annotation.Contended;
import org.openjdk.jol.info.ClassLayout;
import support.Jvm;

/**
 * Q3: @Contended.
 *
 * @jdk.internal.vm.annotation.Contended asks the JVM itself to pad a field (or a whole class): it adds
 * 128 bytes of padding around it (-XX:ContendedPaddingWidth changes that). Fields can share a group:
 * @Contended("writer") puts fields with the same group name together, padded from other groups.
 *
 * The catch: it's a JDK-INTERNAL annotation.
 * - Compiling needs --add-exports java.base/jdk.internal.vm.annotation=ALL-UNNAMED
 *   (this module's build.gradle.kts adds it).
 * - At run time, the JVM IGNORES it outside the JDK unless you start with -XX:-RestrictContended.
 *   No error and no warning: you just silently get no padding. This answer prints the layout both ways
 *   (each in a child JVM), then times two threads with the flag on.
 * That's why libraries still use the class-hierarchy trick (Q2): it works everywhere with no flags.
 *
 * The JDK uses it itself, with no flags needed: Thread's random-number fields, the Cell class inside
 * LongAdder/Striped64 (Q5), ConcurrentHashMap's CounterCell, and the ForkJoinPool's work queues.
 *
 * Remember:
 * - @Contended = JVM-managed padding (128 bytes), but needs -XX:-RestrictContended outside the JDK, and is
 *   silently ignored without it.
 * - Libraries prefer class-hierarchy padding, which needs no flags.
 * - LongAdder's cells are @Contended: that's part of why it scales (Q5).
 */
public final class Q3 {

    static final String RESTRICT_OFF = "-XX:-RestrictContended";
    static final String JOL_EXPORT = "--add-exports=java.base/jdk.internal.vm.annotation=ALL-UNNAMED";   // so JOL can read the annotation

    static final class ContendedCounters {
        @Contended
        volatile long a;
        @Contended
        volatile long b;
    }

    static void printLayout(List<String> flags) {
        Jvm.runAndCapture(Q3.class, flags, "layout").stream()
                .filter(line -> line.contains(" long ") || line.contains("Instance size"))
                .forEach(line -> System.out.println("    " + line.strip()));
    }

    @SuppressWarnings("NonAtomicOperationOnVolatileField")
    public static void main(String[] args) throws InterruptedException {
        if (args.length > 0 && args[0].equals("layout")) {           // the child JVMs started by printLayout
            System.out.println(ClassLayout.parseClass(ContendedCounters.class).toPrintable());
            return;
        }
        if (!Jvm.isChild()) {
            System.out.println("without " + RESTRICT_OFF + " (the annotation is silently ignored):");
            printLayout(List.of(JOL_EXPORT));
            System.out.println("with " + RESTRICT_OFF + ":");
            printLayout(List.of(JOL_EXPORT, RESTRICT_OFF));
        }
        if (Jvm.relaunchWith(List.of(RESTRICT_OFF), Q3.class, args)) {
            return;
        }
        ContendedCounters counters = new ContendedCounters();
        long millis = Q1.timeMillis(
                () -> { for (long i = 0; i < Q1.ITERATIONS; i++) { counters.a++; } },
                () -> { for (long i = 0; i < Q1.ITERATIONS; i++) { counters.b++; } });
        System.out.printf("two threads on @Contended fields: %,d ms (like Q2's padded version)%n", millis);
        // without -XX:-RestrictContended (the annotation is silently ignored):
        //     16   8   long ContendedCounters.a   N/A
        //     24   8   long ContendedCounters.b   N/A          (8 bytes apart: the same line)
        //     Instance size: 32 bytes
        // with -XX:-RestrictContended:
        //     144  8   long ContendedCounters.a   N/A
        //     280  8   long ContendedCounters.b   N/A          (128 bytes of padding around each)
        //     Instance size: 288 bytes
        // two threads on @Contended fields: ~500-650 ms
    }
}
