package aeron.examples;

import io.aeron.Aeron;
import io.aeron.FragmentAssembler;
import io.aeron.Publication;
import io.aeron.Subscription;
import io.aeron.driver.MediaDriver;
import org.agrona.concurrent.UnsafeBuffer;
import support.JvmFlags;

/**
 * The same as IPC, but over UDP: only the channel changes. A FragmentAssembler handles big messages.
 */
public final class UdpExample {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, UdpExample.class, args)) {
            return;
        }
        String channel = "aeron:udp?endpoint=localhost:20123";
        try (MediaDriver driver = MediaDriver.launchEmbedded(new MediaDriver.Context().dirDeleteOnShutdown(true));
             Aeron aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
             Subscription subscription = aeron.addSubscription(channel, 7);
             Publication publication = aeron.addPublication(channel, 7)) {

            while (!publication.isConnected()) {
                Thread.onSpinWait();
            }
            UnsafeBuffer buffer = new UnsafeBuffer(new byte[64]);
            buffer.putLong(0, 123_456L);
            while (publication.offer(buffer, 0, 8) < 0) {
                Thread.onSpinWait();
            }

            FragmentAssembler handler = new FragmentAssembler((data, offset, length, header) ->
                    System.out.println("received " + data.getLong(offset) + " over UDP"));   // received 123456 over UDP
            while (subscription.poll(handler, 10) == 0) {
                Thread.onSpinWait();
            }
        }
    }
}
