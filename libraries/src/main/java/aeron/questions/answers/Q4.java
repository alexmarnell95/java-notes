package aeron.questions.answers;

import io.aeron.Aeron;
import io.aeron.Publication;
import io.aeron.Subscription;
import io.aeron.driver.MediaDriver;
import io.aeron.driver.ThreadingMode;
import io.aeron.logbuffer.FragmentHandler;
import java.util.concurrent.atomic.AtomicBoolean;
import org.HdrHistogram.Histogram;
import org.agrona.concurrent.UnsafeBuffer;
import support.JvmFlags;

/**
 * Q4: Putting it together: measuring round-trip latency.
 *
 *   ping thread --(stream 1: timestamp)--> pong thread
 *   ping thread <--(stream 2: same bytes)-- pong thread
 * The ping thread records (now - timestamp) for each echo: a full ROUND TRIP. One-way latency is
 * roughly half. Measuring the round trip on one machine avoids comparing clocks on different machines.
 *
 * The media driver runs DEDICATED threads here (a conductor, a sender and a receiver), each
 * busy-spinning, the normal low-latency setup. IPC goes through shared memory only. UDP also goes
 * through the operating system's network stack (here only loopback), which costs microseconds per hop.
 *
 * Typical results on a desktop: IPC round trips well under a microsecond at the median, UDP loopback
 * of around ten microseconds or more. Across a real network, add the wire and the switches (and kernel-bypass network
 * cards, which are often used with Aeron to cut that down).
 *
 * Remember:
 * - Ping-pong + HdrHistogram is the standard way to measure messaging latency.
 * - Warm up first. Keep the threads busy-spinning (and pinned to cores, in production).
 * - IPC: under a microsecond. UDP via the kernel: ~ 10-50 us. The network itself adds more.
 */
public final class Q4 {

    static Histogram pingPong(Aeron aeron, String channel, int warmup, int measured) throws InterruptedException {
        Histogram histogram = new Histogram(10_000_000_000L, 3);
        try (Publication ping = aeron.addPublication(channel, 1);
             Subscription pingSub = aeron.addSubscription(channel, 1);
             Publication pong = aeron.addPublication(channel, 2);
             Subscription pongSub = aeron.addSubscription(channel, 2)) {

            while (!ping.isConnected() || !pong.isConnected()) {
                Thread.onSpinWait();
            }

            AtomicBoolean running = new AtomicBoolean(true);
            Thread ponger = Thread.ofPlatform().name("pong").start(() -> {
                FragmentHandler echo = (buffer, offset, length, header) -> {
                    while (pong.offer(buffer, offset, length) < 0) {
                        Thread.onSpinWait();
                    }
                };
                while (running.get()) {
                    if (pingSub.poll(echo, 10) == 0) {
                        Thread.onSpinWait();
                    }
                }
            });

            UnsafeBuffer message = new UnsafeBuffer(new byte[32]);
            int[] count = {0};
            FragmentHandler record = (buffer, offset, length, header) -> {
                long rtt = System.nanoTime() - buffer.getLong(offset);
                if (count[0]++ >= warmup) {
                    histogram.recordValue(rtt);
                }
            };
            for (int i = 0; i < warmup + measured; i++) {
                message.putLong(0, System.nanoTime());
                while (ping.offer(message, 0, 32) < 0) {
                    Thread.onSpinWait();
                }
                int before = count[0];
                while (count[0] == before) {
                    pongSub.poll(record, 1);                  // wait for the echo
                }
            }
            running.set(false);
            ponger.join();
        }
        return histogram;
    }

    static void print(String name, Histogram h) {
        System.out.printf("%-14s %,d round trips: p50 %,7.1f us  p99 %,7.1f us  p99.9 %,8.1f us  max %,9.1f us%n", name,
                h.getTotalCount(), h.getValueAtPercentile(50) / 1_000.0, h.getValueAtPercentile(99) / 1_000.0,
                h.getValueAtPercentile(99.9) / 1_000.0, h.getMaxValue() / 1_000.0);
    }

    public static void main(String[] args) throws InterruptedException {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q4.class, args)) {
            return;
        }
        MediaDriver.Context driverContext = new MediaDriver.Context()
                .threadingMode(ThreadingMode.DEDICATED)       // separate conductor, sender and receiver threads
                .dirDeleteOnStart(true).dirDeleteOnShutdown(true);

        try (MediaDriver driver = MediaDriver.launchEmbedded(driverContext);
             Aeron aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()))) {
            print("IPC", pingPong(aeron, "aeron:ipc", 20_000, 100_000));
            print("UDP loopback", pingPong(aeron, "aeron:udp?endpoint=localhost:20122", 20_000, 100_000));
        }
        // IPC            p50 ~ 0.3 us, p99 ~ 3 us     (shared memory only)
        // UDP loopback   p50 ~ 12 us,  p99 ~ 45 us    (through the OS network stack twice per round trip)
        // the maxes (hundreds of us to tens of ms) are OS hiccups: a desktop isn't a tuned trading server
    }
}
