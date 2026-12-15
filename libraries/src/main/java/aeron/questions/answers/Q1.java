package aeron.questions.answers;

import io.aeron.Aeron;
import io.aeron.Publication;
import io.aeron.Subscription;
import io.aeron.driver.MediaDriver;
import io.aeron.driver.ThreadingMode;
import io.aeron.logbuffer.FragmentHandler;
import org.agrona.concurrent.UnsafeBuffer;
import support.JvmFlags;

/**
 * Q1: What Aeron is: publishing and subscribing over IPC.
 *
 * Aeron is a messaging transport for very low latency and high throughput, by Real Logic. It sends
 * messages between threads, processes and machines over shared memory (IPC) or UDP (unicast and
 * multicast). Trading systems use it heavily, and Aeron Archive (recording/replay) and Aeron Cluster
 * (Raft-based replicated services) are built on top of it.
 *
 * The MEDIA DRIVER does the actual work: it owns the log buffers (memory-mapped files), and the
 * network sending and receiving. Your code is a CLIENT (an Aeron instance) that talks to the driver
 * through shared memory. The driver can run in its own process (normal in production, often on
 * dedicated cores) or EMBEDDED in your process, as here.
 *
 * - CHANNEL: where the messages go. "aeron:ipc" (same machine), "aeron:udp?endpoint=host:port"...
 * - STREAM ID: an int that separates independent streams on the same channel.
 * - PUBLICATION: send with offer(buffer, offset, length).
 * - SUBSCRIPTION: receive by POLLING: poll(handler, limit) calls handler.onFragment(buffer, offset,
 *   length, header) for each message waiting, up to limit, and returns how many. No callbacks on
 *   other threads, and nothing blocks. You poll from your own loop, with an idle strategy (Agrona Q6).
 *
 * Remember:
 * - Media driver (does the I/O) + clients (your code). Channel + stream id identify a stream.
 * - Publication.offer() to send, Subscription.poll() to receive. Both non-blocking.
 * - Close everything (try-with-resources): subscriptions and publications, then Aeron, then the driver.
 */
public final class Q1 {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q1.class, args)) {
            return;
        }
        MediaDriver.Context driverContext = new MediaDriver.Context()
                .threadingMode(ThreadingMode.SHARED)          // one driver thread: fine for examples
                .dirDeleteOnStart(true)
                .dirDeleteOnShutdown(true);

        try (MediaDriver driver = MediaDriver.launchEmbedded(driverContext);
             Aeron aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
             Subscription subscription = aeron.addSubscription("aeron:ipc", 10);
             Publication publication = aeron.addPublication("aeron:ipc", 10)) {

            System.out.println("driver directory: " + driver.aeronDirectoryName());
            while (!publication.isConnected()) {
                Thread.onSpinWait();                          // wait until the subscription has joined
            }

            UnsafeBuffer buffer = new UnsafeBuffer(new byte[64]);
            for (int i = 1; i <= 5; i++) {
                int length = buffer.putStringWithoutLengthAscii(0, "message " + i);
                long result;
                while ((result = publication.offer(buffer, 0, length)) < 0) {
                    Thread.onSpinWait();                      // Q2 handles the reasons properly
                }
                System.out.println("offered message " + i + ", new stream position " + result);
            }

            FragmentHandler handler = (data, offset, length, header) ->
                    System.out.println("received: " + data.getStringWithoutLengthAscii(offset, length)
                            + " (session " + header.sessionId() + ", stream " + header.streamId() + ")");
            int received = 0;
            while (received < 5) {
                received += subscription.poll(handler, 10);   // up to 10 messages per poll
            }
        }
        // offered message 1, new stream position 64 ... message 5, position 320 (each message takes 64 bytes:
        // a 32-byte header + the data, aligned to 32 bytes)
        // received: message 1 (session ..., stream 10) ... received: message 5
    }
}
