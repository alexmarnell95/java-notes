package log4j.questions.answers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.apache.logging.log4j.CloseableThreadContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

/**
 * Q5: ThreadContext (MDC): tagging every line with a request id.
 *
 * ThreadContext (called MDC, "Mapped Diagnostic Context", in SLF4J) is a per-THREAD map of key/values.
 * Put requestId and user in at the start of a request, and %X{requestId} in the pattern prints them on
 * every line logged by that thread, from any class, without passing them around. When many requests
 * interleave, you can then grep one request's lines.
 *
 * Clearing: the map belongs to the THREAD, not the request. A pooled thread that handles request A and
 * then request B still carries A's id unless you remove it. Request B's lines would then be tagged as
 * A: misleading and hard to spot. Always clear it in finally, or use CloseableThreadContext with
 * try-with-resources, which restores the old values automatically.
 *
 * Remember:
 * - Set the context at the ENTRY point of each request or message, and clear it in finally.
 * - It doesn't follow work onto other threads automatically. Copy it into tasks you submit to executors.
 */
public final class Q5 {

    static {
        System.setProperty("log4j2.configurationFile", "log4j/context-log4j2.xml");
    }

    private static final Logger LOG = LogManager.getLogger(Q5.class);

    @SuppressWarnings("try")        // ctx is only there to be closed: that clears the context
    static void handleRequest(String requestId, String user) {
        try (CloseableThreadContext.Instance ctx = CloseableThreadContext.put("requestId", requestId).put("user", user)) {
            LOG.info("request received");
            validate();
            LOG.info("request done");
        }                                                  // the context is cleared here
    }

    static void validate() {
        LOG.info("validating (no id passed in, but it's on the line)");
    }

    public static void main(String[] args) throws InterruptedException {
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            pool.submit(() -> handleRequest("REQ-1", "alice"));
            pool.submit(() -> handleRequest("REQ-2", "bob"));
        }

        ExecutorService single = Executors.newSingleThreadExecutor();
        single.submit(() -> {
            ThreadContext.put("requestId", "REQ-3");      // put, but never removed: the bug
            LOG.info("handling REQ-3");
        });
        single.submit(() -> LOG.info("handling REQ-4... but the line still says REQ-3"));
        single.shutdown();
        single.awaitTermination(1, java.util.concurrent.TimeUnit.SECONDS);
    }
}
