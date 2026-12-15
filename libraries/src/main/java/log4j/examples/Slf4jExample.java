package log4j.examples;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Code logs through the SLF4J facade; the log4j-slf4j2-impl provider sends it to Log4j.
 */
public final class Slf4jExample {

    static {
        System.setProperty("log4j2.configurationFile", "log4j/info-log4j2.xml");
    }

    private static final Logger LOG = LoggerFactory.getLogger(Slf4jExample.class);

    public static void main(String[] args) {
        LOG.info("hello from SLF4J, {} handles the output", "Log4j");
    }
}
