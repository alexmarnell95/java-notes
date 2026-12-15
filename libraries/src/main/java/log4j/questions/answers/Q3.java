package log4j.questions.answers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Q3: Logging well: parameters, laziness and exceptions.
 *
 * log.debug("x=" + expensive()): Java builds the string, and calls expensive(), BEFORE debug() is even
 * called. That work is wasted when DEBUG is off.
 *
 * Fixes:
 *   log.debug("x={}", value)                  {} placeholders: the message is only formatted if
 *                                             enabled. (The ARGUMENT is still evaluated.)
 *   log.debug("x={}", () -> expensive())      a lambda Supplier: expensive() only runs if enabled
 *   if (log.isDebugEnabled()) { ... }         for a block of costly work
 *
 * Exceptions: pass the exception as the LAST argument, and Log4j prints its full stack trace:
 *   log.error("could not load order {}", id, e)
 * Not log.error("failed: " + e), which loses the stack trace, and not e.printStackTrace().
 *
 * Remember:
 * - Always use {} placeholders, never string concatenation, in log calls.
 * - Use a lambda when computing the argument itself is expensive.
 * - Exception last = stack trace logged. Log an exception ONCE (where it's handled), not at every level.
 */
public final class Q3 {

    static {
        System.setProperty("log4j2.configurationFile", "log4j/info-log4j2.xml");
    }

    private static final Logger LOG = LogManager.getLogger(Q3.class);
    private static int expensiveCalls;

    static String expensiveSummary() {
        expensiveCalls++;
        return "summary of 10,000 orders";
    }

    public static void main(String[] args) {
        LOG.debug("concatenated: " + expensiveSummary());            // DEBUG is off, but it still ran
        System.out.println("after concatenation, expensive calls = " + expensiveCalls);       // 1

        LOG.debug("lambda: {}", () -> expensiveSummary());            // not run
        if (LOG.isDebugEnabled()) {
            LOG.debug("guarded: {}", expensiveSummary());             // not run
        }
        System.out.println("after lambda and guard, expensive calls = " + expensiveCalls);    // still 1

        LOG.info("order {} for {} placed by {}", 42, "keyboard", "alice");

        try {
            Integer.parseInt("forty-two");
        } catch (NumberFormatException e) {
            LOG.error("could not parse quantity '{}'", "forty-two", e);   // exception last: stack trace printed
        }
    }
}
