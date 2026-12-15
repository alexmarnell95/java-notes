package log4j.examples;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A logger per class, levels, {} placeholders, and an exception logged with its stack trace.
 */
public final class BasicLoggingExample {

    static {
        System.setProperty("log4j2.configurationFile", "log4j/info-log4j2.xml");  // normally: just ship a log4j2.xml
    }

    private static final Logger LOG = LogManager.getLogger(BasicLoggingExample.class);

    public static void main(String[] args) {
        LOG.debug("hidden: the config is at INFO");
        LOG.info("user {} logged in from {}", "alice", "10.0.0.7");
        LOG.warn("password expires in {} days", 3);
        try {
            throw new IllegalStateException("database unavailable");
        } catch (IllegalStateException e) {
            LOG.error("could not save order {}", 42, e);       // exception last: stack trace included
        }
    }
}
