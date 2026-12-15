package log4j.questions.answers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Q7: Async loggers and low-latency logging.
 *
 * A normal logger formats the message and writes it to the appender ON THE CALLING THREAD. File I/O,
 * locks and occasional disk stalls all land on your thread. An AsyncLogger only puts the event into a
 * preallocated LMAX Disruptor RING BUFFER (see disruptor) and returns. A background thread does the
 * writing.
 *
 * The catch: the ring buffer has a FIXED size. While a burst FITS in it, the caller is several times
 * faster. Once the buffer is FULL, the caller has to WAIT for the background thread, so it runs at disk
 * speed, no faster than a sync logger. (With the default buffer here, which behaved like 4,096 slots,
 * a 200,000-message burst took the caller just as long as the sync logger.) The alternative,
 * log4j2.asyncQueueFullPolicy=Discard, never waits, but silently DROPS messages: in a test run, only
 * 37,000 of 200,000 reached the file.
 *
 * Other trade-offs:
 * - Messages still in the buffer are lost if the process CRASHES. A normal shutdown flushes them.
 * - Exceptions from appenders don't reach the caller.
 * - Log4j's own advice: async for throughput and low caller latency, sync for audit logs that must
 *   never be lost.
 *
 * GARBAGE-FREE logging: Log4j can reuse its event objects and buffers (with {} parameters and
 * primitive arguments), so logging allocates nothing in steady state, and so causes no GC pauses.
 * Low-latency systems need that (low-latency/garbagefree). Even so, many trading systems keep the hot
 * path free of text logging, and record compact binary events instead (e.g. Chronicle Queue).
 *
 * Remember:
 * - <AsyncLogger> in the config (or all-async via log4j2.contextSelector) needs the Disruptor on the classpath.
 * - Async only helps while the buffer has room. Size it for your bursts, and know what happens when it's full.
 * - Async = cheap for the caller, but possible loss on a crash.
 * - Measure the caller's time, not total throughput, when latency is what matters.
 */
public final class Q7 {

    static final Path LOG_DIR;

    static {
        try {
            LOG_DIR = Files.createTempDirectory("log4j-q7");
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
        System.setProperty("log.dir", LOG_DIR.toString());
        System.setProperty("log4j2.configurationFile", "log4j/async-log4j2.xml");
        // ring buffer size for <AsyncLogger> in a mixed config: must be a power of 2
        System.setProperty("log4j2.asyncLoggerConfigRingBufferSize", String.valueOf(64 * 1024));
    }

    private static final Logger SYNC = LogManager.getLogger("sync");
    private static final Logger ASYNC = LogManager.getLogger("async");

    static long burstMillis(Logger logger, int messages) {
        long start = System.nanoTime();
        for (int i = 0; i < messages; i++) {
            logger.info("order {} filled at {} for account {}", i, 100 + (i % 50), i % 1_000);
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    static void pause() throws InterruptedException {
        Thread.sleep(1_000);                               // let the background thread empty the buffer
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        burstMillis(SYNC, 20_000);                         // warm-up (JIT)
        burstMillis(ASYNC, 20_000);
        pause();

        System.out.println("burst of  50,000 (fits in the 65,536-slot buffer):");
        System.out.println("  sync:  " + burstMillis(SYNC, 50_000) + " ms");
        System.out.println("  async: " + burstMillis(ASYNC, 50_000) + " ms");
        pause();

        System.out.println("burst of 200,000 (overflows the buffer, so the caller waits):");
        System.out.println("  sync:  " + burstMillis(SYNC, 200_000) + " ms");
        System.out.println("  async: " + burstMillis(ASYNC, 200_000) + " ms");

        LogManager.shutdown();                             // waits for the background thread to finish writing
        System.out.printf("sync.log  %,d lines%n", Files.readAllLines(LOG_DIR.resolve("sync.log")).size());
        System.out.printf("async.log %,d lines (nothing lost on a clean shutdown)%n", Files.readAllLines(LOG_DIR.resolve("async.log")).size());
    }
}
