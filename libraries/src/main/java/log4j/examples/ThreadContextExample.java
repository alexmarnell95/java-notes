package log4j.examples;

import org.apache.logging.log4j.CloseableThreadContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Tag every log line from this thread with a request id (%X{requestId} in the pattern).
 */
public final class ThreadContextExample {

    static {
        System.setProperty("log4j2.configurationFile", "log4j/context-log4j2.xml");
    }

    private static final Logger LOG = LogManager.getLogger(ThreadContextExample.class);

    @SuppressWarnings("try")        // ctx is only there to be closed: that clears the context
    public static void main(String[] args) {
        try (var ctx = CloseableThreadContext.put("requestId", "REQ-1").put("user", "alice")) {
            LOG.info("loading basket");
            LOG.info("charging card");
        }                                                     // removed again here
        LOG.info("outside the request: no id");
    }
}
