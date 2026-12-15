package aeron.examples;

import io.aeron.Aeron;
import io.aeron.Publication;
import io.aeron.Subscription;
import io.aeron.driver.MediaDriver;
import org.agrona.concurrent.UnsafeBuffer;
import support.JvmFlags;

/**
 * An embedded media driver, a publication and a subscription on aeron:ipc.
 */
public final class IpcPubSubExample {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, IpcPubSubExample.class, args)) {
            return;
        }
        try (MediaDriver driver = MediaDriver.launchEmbedded(new MediaDriver.Context().dirDeleteOnShutdown(true));
             Aeron aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
             Subscription subscription = aeron.addSubscription("aeron:ipc", 1001);
             Publication publication = aeron.addPublication("aeron:ipc", 1001)) {

            while (!publication.isConnected()) {
                Thread.onSpinWait();
            }
            UnsafeBuffer buffer = new UnsafeBuffer(new byte[64]);
            int length = buffer.putStringWithoutLengthAscii(0, "hello aeron");
            while (publication.offer(buffer, 0, length) < 0) {        // negative = not sent yet: retry
                Thread.onSpinWait();
            }

            int received = 0;
            while (received == 0) {
                received = subscription.poll((data, offset, len, header) ->
                        System.out.println(data.getStringWithoutLengthAscii(offset, len)), 10);   // hello aeron
            }
        }
    }
}
