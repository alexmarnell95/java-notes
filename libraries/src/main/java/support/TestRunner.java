package support;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.util.Optional;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

/**
 * Runs JUnit test classes from a main method and prints one line per test.
 *
 * The junit and mockito answers live in src/main (like every other topic), so Gradle's `test` task
 * doesn't see them. Their main methods call this instead. IntelliJ can also run them directly from
 * the green arrows next to each @Test. In a real project, tests go in src/test/java and run with
 * ./gradlew test.
 */
public final class TestRunner {

    private TestRunner() {
    }

    public static void run(Class<?>... testClasses) {
        LauncherDiscoveryRequestBuilder builder = LauncherDiscoveryRequestBuilder.request();
        for (Class<?> c : testClasses) {
            builder.selectors(selectClass(c));
        }
        LauncherDiscoveryRequest request = builder.build();

        PrintingListener printer = new PrintingListener();
        SummaryGeneratingListener summary = new SummaryGeneratingListener();
        Launcher launcher = LauncherFactory.create();
        launcher.execute(request, printer, summary);

        TestExecutionSummary s = summary.getSummary();
        System.out.printf("%d test(s): %d passed, %d failed, %d skipped, %d aborted%n",
                s.getTestsFoundCount(), s.getTestsSucceededCount(), s.getTestsFailedCount(),
                s.getTestsSkippedCount(), s.getTestsAbortedCount());
    }

    private static final class PrintingListener implements TestExecutionListener {
        private TestPlan plan;

        @Override
        public void testPlanExecutionStarted(TestPlan testPlan) {
            this.plan = testPlan;
        }

        @Override
        public void executionSkipped(TestIdentifier id, String reason) {
            System.out.println("  SKIP    " + name(id) + " (" + reason + ")");
        }

        @Override
        public void executionFinished(TestIdentifier id, TestExecutionResult result) {
            if (!id.isTest()) {
                result.getThrowable().ifPresent(t -> System.out.println("  ERROR   " + name(id) + ": " + t));
                return;
            }
            String message = result.getThrowable().map(t -> ": " + t.getClass().getSimpleName() + " " + firstLine(t.getMessage())).orElse("");
            switch (result.getStatus()) {
                case SUCCESSFUL -> System.out.println("  PASS    " + name(id));
                case FAILED -> System.out.println("  FAIL    " + name(id) + message);
                case ABORTED -> System.out.println("  ABORTED " + name(id) + message);
            }
        }

        /** The display name, prefixed by its @Nested class or parameterized test, if any. */
        private String name(TestIdentifier id) {
            Optional<TestIdentifier> parent = plan.getParent(id);
            if (parent.isPresent() && parent.get().getSource().isPresent()
                    && !parent.get().getDisplayName().equals(rootClassName(parent.get()))) {
                return parent.get().getDisplayName() + " > " + id.getDisplayName();
            }
            return id.getDisplayName();
        }

        private String rootClassName(TestIdentifier container) {
            return plan.getParent(container).flatMap(p -> p.getSource()).isPresent() ? "" : container.getDisplayName();
        }

        private static String firstLine(String s) {
            if (s == null) {
                return "";
            }
            return s.lines().map(String::strip).filter(line -> !line.isEmpty()).findFirst().orElse("");
        }
    }
}
