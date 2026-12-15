package log4j.questions.answers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * Q6: SLF4J: the logging facade.
 *
 * A FACADE is just an API with no output of its own. SLF4J (Simple Logging Facade for Java) is what
 * most LIBRARIES log through. The APPLICATION then chooses the real implementation (Log4j, Logback,
 * java.util.logging) by adding a "provider" (binding) jar. A library never forces its own logging
 * framework on you.
 *
 * Here: org.slf4j.Logger -> log4j-slf4j2-impl (the provider) -> Log4j core -> the same log4j2 config.
 * Swap the provider for Logback, and this code doesn't change.
 *
 * Remember:
 * - Libraries: depend on slf4j-api only. Applications: add exactly ONE provider. With none, SLF4J
 *   prints a warning and discards everything. With two, it warns and picks one.
 * - The API is nearly the same as Log4j's: {} placeholders, exception last, MDC instead of ThreadContext.
 * - Bridges route OTHER APIs into one place (e.g. jul-to-slf4j, log4j-to-slf4j), so the whole app logs
 *   through one configuration. Don't create loops (slf4j -> log4j -> slf4j).
 */
public final class Q6 {

    static {
        System.setProperty("log4j2.configurationFile", "log4j/info-log4j2.xml");
    }

    private static final Logger LOG = LoggerFactory.getLogger(Q6.class);

    public static void main(String[] args) {
        LOG.info("logged through SLF4J, written by Log4j");
        LOG.debug("not shown: the root is at INFO");
        LOG.info("order {} total {}p", 42, 1_999);

        MDC.put("requestId", "REQ-9");                      // stored in Log4j's ThreadContext
        System.out.println("MDC value seen by Log4j: " + org.apache.logging.log4j.ThreadContext.get("requestId"));
        MDC.clear();

        LOG.atInfo().setMessage("fluent API (SLF4J 2)").addArgument(() -> "computed lazily").log();
        LOG.warn("something odd", new IllegalStateException("example"));
        System.out.println("provider: " + LoggerFactory.getILoggerFactory().getClass().getName());
    }
}
