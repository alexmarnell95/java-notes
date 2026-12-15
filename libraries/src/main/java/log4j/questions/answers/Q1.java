package log4j.questions.answers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Q1: Why a logging framework, and log levels.
 *
 * System.out.println has no levels, no timestamps, no thread names, and no way to switch messages on
 * or off, or send them to files, without changing the code. A logger lets CONFIGURATION decide what's
 * shown and where it goes, so the code just records what happened.
 *
 * Levels, from most to least detailed: TRACE < DEBUG < INFO < WARN < ERROR < FATAL.
 * A logger set to level L outputs messages at L and above. This module's default config
 * (resources/log4j2.xml) is at WARN, so only WARN, ERROR and FATAL appear below.
 * With NO configuration at all, Log4j shows ERROR and above, and warns that the configuration is missing.
 *
 * API vs implementation: log4j-api holds Logger and LogManager, which your code uses. log4j-core is the
 * implementation that reads the configuration and writes output. Code depends only on the API, so the
 * implementation can be swapped (Q6).
 *
 * Remember:
 * - private static final Logger LOG = LogManager.getLogger(MyClass.class); one logger per class,
 *   named after the class.
 * - INFO for business events, WARN for something unexpected that was handled, ERROR for failures
 *   needing attention, DEBUG/TRACE for developer detail.
 */
public final class Q1 {

    private static final Logger LOG = LogManager.getLogger(Q1.class);

    public static void main(String[] args) {
        System.out.println("logger name: " + LOG.getName() + ", level: " + LOG.getLevel());
        LOG.trace("trace: entering main");
        LOG.debug("debug: config loaded");
        LOG.info("info: order 42 placed");
        LOG.warn("warn: price feed slow, using cached price");
        LOG.error("error: payment service unavailable");
        LOG.fatal("fatal: cannot open database, shutting down");
    }
}
