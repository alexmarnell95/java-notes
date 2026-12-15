package aeron.questions.answers;

import io.aeron.Aeron;
import io.aeron.FragmentAssembler;
import io.aeron.Publication;
import io.aeron.Subscription;
import io.aeron.driver.MediaDriver;
import io.aeron.driver.ThreadingMode;
import io.aeron.logbuffer.FragmentHandler;
import java.util.ArrayList;
import java.util.List;
import org.agrona.concurrent.UnsafeBuffer;
import support.JvmFlags;

/**
 * Q3: UDP, and messages bigger than one packet.
 *
 * "aeron:udp?endpoint=localhost:20121" sends over UDP to that address (the subscriber listens on it).
 * Plain UDP may lose, duplicate or reorder packets (see networking). Aeron makes it RELIABLE and
 * ORDERED itself: every frame has a stream position, the receiver spots gaps and sends NAKs (negative
 * acknowledgements) to ask for retransmission, and status messages give flow control. That's all
 * without TCP's head-of-line blocking or Nagle delays, and it works with MULTICAST too.
 *
 * FRAGMENTATION: one network packet holds up to the MTU (~1.4 KB by default). A bigger message is
 * split into FRAGMENTS, each delivered separately to your FragmentHandler (with BEGIN/END flags in the
 * header). Wrap the handler in a FragmentAssembler, and it puts the pieces back together and calls
 * your handler ONCE with the whole message. Messages that fit in one fragment are passed straight through.
 *
 * Remember:
 * - Aeron over UDP is reliable and ordered (NAKs + retransmits + flow control), and supports multicast.
 * - Messages larger than the MTU arrive in fragments. Use a FragmentAssembler, unless all messages are small.
 * - Prefer small messages (under the MTU) on the hot path: no reassembly, and tryClaim works.
 */
public final class Q3 {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q3.class, args)) {
            return;
        }
        String channel = "aeron:udp?endpoint=localhost:20121";
        MediaDriver.Context driverContext = new MediaDriver.Context()
                .threadingMode(ThreadingMode.SHARED).dirDeleteOnStart(true).dirDeleteOnShutdown(true);

        try (MediaDriver driver = MediaDriver.launchEmbedded(driverContext);
             Aeron aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
             Subscription subscription = aeron.addSubscription(channel, 30);
             Publication publication = aeron.addPublication(channel, 30)) {

            while (!publication.isConnected()) {
                Thread.onSpinWait();
            }
            System.out.println("MTU " + publication.maxPayloadLength() + " bytes of data per fragment, max message " + publication.maxMessageLength());

            UnsafeBuffer big = new UnsafeBuffer(new byte[10_000]);
            for (int i = 0; i < big.capacity(); i++) {
                big.putByte(i, (byte) ('a' + i % 26));
            }
            for (int copy = 0; copy < 2; copy++) {                   // send it twice: once per handler below
                while (publication.offer(big, 0, big.capacity()) < 0) {
                    Thread.onSpinWait();
                }
            }

            List<Integer> fragmentSizes = new ArrayList<>();
            FragmentHandler raw = (buffer, offset, length, header) -> fragmentSizes.add(length);
            while (fragmentSizes.stream().mapToInt(Integer::intValue).sum() < 10_000) {
                subscription.poll(raw, 1);                           // one fragment at a time, so we stop after message 1
            }
            System.out.println("without an assembler: " + fragmentSizes.size() + " fragments " + fragmentSizes);

            int[] wholeLength = {0};
            FragmentAssembler assembler = new FragmentAssembler((buffer, offset, length, header) -> wholeLength[0] = length);
            while (wholeLength[0] == 0) {
                subscription.poll(assembler, 10);
            }
            System.out.println("with a FragmentAssembler: one message of " + wholeLength[0] + " bytes");
        }
        // MTU 1376 bytes of data per fragment, ...
        // without an assembler: 8 fragments [1376, 1376, 1376, 1376, 1376, 1376, 1376, 368]
        // with a FragmentAssembler: one message of 10000 bytes
    }
}
