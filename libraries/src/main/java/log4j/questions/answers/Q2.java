package log4j.questions.answers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Q2: Configuration: appenders, layouts and logger levels.
 *
 * APPENDER: where output goes (Console, File, RollingFile, Socket...).
 * LAYOUT: what each line looks like. PatternLayout uses %d (date), %t (thread), %level, %logger{1}
 *   (the last part of the logger name), %msg and %n (newline).
 * LOGGERS: named, with a level. Names form a HIERARCHY by dots: "log4j.questions" is the parent of
 *   "log4j.questions.answers.Q2". A logger without its own setting inherits its parent's level and
 *   appenders, up to the ROOT logger. So one line can turn on DEBUG for a whole package.
 *
 * Choosing the configuration: Log4j reads the system property log4j2.configurationFile (a file path or
 * a classpath resource). Otherwise it looks for log4j2-test.xml, then log4j2.xml, on the classpath.
 * The static block below sets the property BEFORE the LOG field is created (static initialisers run in
 * the order they're written). In a real app you'd pass -Dlog4j2.configurationFile=... or ship one log4j2.xml.
 *
 * Remember:
 * - Configure in XML (or properties/YAML/JSON), never in code: operations can change levels without a rebuild.
 * - Logger levels inherit by package name. Turn on DEBUG for one package, not for everything.
 */
public final class Q2 {

    static {
        System.setProperty("log4j2.configurationFile", "log4j/levels-log4j2.xml");
    }

    private static final Logger LOG = LogManager.getLogger(Q2.class);

    static final class Payments {
        private static final Logger LOG = LogManager.getLogger(Payments.class);   // ...Q2.Payments: DEBUG

        static void charge(long pence) {
            LOG.debug("charging {} pence", pence);
            LOG.info("payment accepted");
        }
    }

    public static void main(String[] args) {
        LOG.debug("not shown: Q2's level comes from the root, which is INFO");
        LOG.info("starting");
        Payments.charge(1_250);                 // its DEBUG line IS shown
        LOG.warn("done, with a warning");
    }
}
