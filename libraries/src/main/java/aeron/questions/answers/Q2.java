package aeron.questions.answers;

import io.aeron.Aeron;
import io.aeron.Publication;
import io.aeron.Subscription;
import io.aeron.driver.MediaDriver;
import io.aeron.driver.ThreadingMode;
import io.aeron.logbuffer.BufferClaim;
import org.agrona.concurrent.UnsafeBuffer;
import support.JvmFlags;

/**
 * Q2: offer results, back pressure and tryClaim.
 *
 * offer() returns the new stream POSITION (> 0) on success, or a NEGATIVE code:
 *   NOT_CONNECTED   no subscriber yet (or it went away). Retry later, or drop the message.
 *   BACK_PRESSURED  the subscriber hasn't kept up, and the publication's buffer window is full. Retry
 *                   after idling a little, or slow the producer down.
 *   ADMIN_ACTION    the log is rotating to a new term. Just retry straight away.
 *   CLOSED / MAX_POSITION_EXCEEDED   fatal for this publication: stop.
 * Aeron NEVER blocks and never silently drops: the producer always finds out, and decides what to do.
 * That's BACK PRESSURE: a slow consumer pushes back on the producer instead of making memory grow forever.
 *
 * tryClaim(length, bufferClaim) reserves space in the log, and you write straight into it
 * (claim.buffer() at claim.offset()), then commit(). That saves a copy compared with offer(), so it's
 * slightly faster. But the message must fit in one frame (up to the MTU, ~1.4 KB by default), and
 * you must always commit() or abort().
 *
 * Remember:
 * - Always check offer()'s result. Retry for BACK_PRESSURED, NOT_CONNECTED and ADMIN_ACTION (with an
 *   idle strategy and usually a limit). Give up on CLOSED.
 * - Back pressure means the consumer is too slow. Size the buffers, speed up the consumer, or shed load.
 * - tryClaim + commit for small messages: zero copy.
 */
public final class Q2 {

    static String describe(long result) {
        if (result > 0) {
            return "ok, position " + result;
        }
        if (result == Publication.NOT_CONNECTED) {
            return "NOT_CONNECTED";
        }
        if (result == Publication.BACK_PRESSURED) {
            return "BACK_PRESSURED";
        }
        if (result == Publication.ADMIN_ACTION) {
            return "ADMIN_ACTION";
        }
        if (result == Publication.CLOSED) {
            return "CLOSED";
        }
        return "MAX_POSITION_EXCEEDED";
    }

    /** Sends one message, retrying the recoverable cases. Returns false if it gave up. */
    static boolean send(Publication publication, UnsafeBuffer buffer, int length) {
        for (int attempt = 0; attempt < 1_000_000; attempt++) {
            long result = publication.offer(buffer, 0, length);
            if (result > 0) {
                return true;
            }
            if (result == Publication.CLOSED || result == Publication.MAX_POSITION_EXCEEDED) {
                return false;                                // can't recover
            }
            Thread.onSpinWait();                             // NOT_CONNECTED, BACK_PRESSURED, ADMIN_ACTION: retry
        }
        return false;                                        // waited long enough: let the caller decide
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q2.class, args)) {
            return;
        }
        MediaDriver.Context driverContext = new MediaDriver.Context()
                .threadingMode(ThreadingMode.SHARED).dirDeleteOnStart(true).dirDeleteOnShutdown(true)
                .ipcTermBufferLength(64 * 1024);              // small buffers, so back pressure comes quickly

        try (MediaDriver driver = MediaDriver.launchEmbedded(driverContext);
             Aeron aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
             Publication publication = aeron.addPublication("aeron:ipc", 20)) {

            UnsafeBuffer buffer = new UnsafeBuffer(new byte[1_024]);
            System.out.println("with no subscriber: " + describe(publication.offer(buffer, 0, 100)));

            try (Subscription subscription = aeron.addSubscription("aeron:ipc", 20)) {
                while (!publication.isConnected()) {
                    Thread.onSpinWait();
                }
                // the first send may have to wait a moment: the driver sets the publication's limit after connecting
                send(publication, buffer, 1_000);
                int sent = 1;
                long result;
                while ((result = publication.offer(buffer, 0, 1_000)) > 0) {      // nobody is polling...
                    sent++;
                }
                System.out.println("after " + sent + " messages with nobody polling: " + describe(result));

                int drained = subscription.poll((b, o, l, h) -> { }, 1_000);
                System.out.println("the subscriber polled " + drained + " messages; sending again: " + send(publication, buffer, 1_000));
                // (the driver raises the publication's limit as the subscriber's position moves on, so send() may retry briefly)

                BufferClaim claim = new BufferClaim();
                while (publication.tryClaim(8, claim) < 0) {
                    Thread.onSpinWait();
                }
                claim.buffer().putLong(claim.offset(), 42L);            // write straight into the log
                claim.commit();
                long[] last = new long[1];
                while (subscription.poll((b, o, l, h) -> last[0] = l == 8 ? b.getLong(o) : last[0], 100) > 0) {
                    // drain everything; the claimed message is the last one
                }
                System.out.println("tryClaim message received: " + last[0]);
                System.out.println("send() with the retry loop: " + send(publication, buffer, 100));
            }
        }
        // with no subscriber: NOT_CONNECTED
        // after ~32 messages with nobody polling: BACK_PRESSURED   (half the 64 KB term buffer, 1,056 bytes each)
        // the subscriber polled ~32 messages; sending again: true
        // tryClaim message received: 42
        // send() with the retry loop: true
    }
}
