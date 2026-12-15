package chroniclequeue.questions.answers;

import java.nio.file.Files;
import java.nio.file.Path;
import net.openhft.chronicle.bytes.MethodReader;
import net.openhft.chronicle.queue.ChronicleQueue;
import net.openhft.chronicle.wire.SelfDescribingMarshallable;
import support.JvmFlags;

/**
 * Q3: Method writers and readers.
 *
 * Define the messages as a Java INTERFACE (one method per message type):
 *   OrderEvents writer = queue.createAppender().methodWriter(OrderEvents.class);
 *   writer.newOrder(order)         writes a message {newOrder: {...order fields...}} to the queue
 *   MethodReader reader = queue.createTailer().methodReader(new RiskService());
 *   reader.readOne()               reads the next message and CALLS riskService.newOrder(order)
 * Chronicle generates the writer and reader code at runtime. Message objects extend
 * SelfDescribingMarshallable, which gives them serialisation, equals, hashCode and a YAML toString().
 *
 * Why it's popular: the service is just a plain Java class implementing an interface. In a unit test,
 * call its methods directly. In production, the queue calls them. And because every input is in the
 * queue, you can REPLAY a day's messages into a new version of the service and compare the outputs.
 * Each service reads one queue and writes another: event-driven microservices without a broker.
 *
 * Remember:
 * - Interface = the message protocol. methodWriter on the appender, methodReader on the tailer.
 * - The reader REUSES the message object it passes in, to avoid garbage. Copy what you need to keep.
 * - readOne() returns false when there's nothing new.
 */
public final class Q3 {

    public static class Order extends SelfDescribingMarshallable {
        String id;
        String symbol;
        long quantity;
        double price;

        public Order id(String id) {
            this.id = id;
            return this;
        }

        public Order symbol(String symbol) {
            this.symbol = symbol;
            return this;
        }

        public Order quantity(long quantity) {
            this.quantity = quantity;
            return this;
        }

        public Order price(double price) {
            this.price = price;
            return this;
        }
    }

    public interface OrderEvents {
        void newOrder(Order order);

        void cancelOrder(String orderId);
    }

    static final class RiskService implements OrderEvents {
        double exposure;

        @Override
        public void newOrder(Order order) {
            exposure += order.quantity * order.price;
            System.out.printf("risk: new order %s for %d %s, exposure now %,.2f%n", order.id, order.quantity, order.symbol, exposure);
        }

        @Override
        public void cancelOrder(String orderId) {
            System.out.println("risk: cancel " + orderId);
        }
    }

    public static void main(String[] args) throws Exception {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, Q3.class, args)) {
            return;
        }
        Path dir = Files.createTempDirectory("chronicle-q3");

        try (ChronicleQueue queue = ChronicleQueue.single(dir.toString())) {
            OrderEvents writer = queue.createAppender().methodWriter(OrderEvents.class);
            writer.newOrder(new Order().id("O-1").symbol("VOD").quantity(100).price(72.15));
            writer.newOrder(new Order().id("O-2").symbol("BARC").quantity(200).price(155.40));
            writer.cancelOrder("O-1");

            MethodReader reader = queue.createTailer().methodReader(new RiskService());
            while (reader.readOne()) {
                // each call dispatches one message to RiskService
            }

            String dump = queue.dump();
            int start = dump.lastIndexOf("# position", dump.indexOf("cancelOrder"));
            System.out.println("the cancel message, as stored:");
            System.out.print(dump.substring(start, dump.indexOf("...", start)));
            System.out.println(new Order().id("O-9").symbol("AZN").quantity(5).price(104.2));   // YAML toString()
        }
        // risk: new order O-1 for 100 VOD, exposure now 7,215.00
        // risk: new order O-2 for 200 BARC, exposure now 38,295.00
        // risk: cancel O-1
        // the cancel message, as stored:
        // # position: ..., header: 2
        // --- !!data #binary
        // cancelOrder: O-1
        // !chroniclequeue.questions.answers.Q3$Order {
        //   id: O-9,
        //   symbol: AZN,
        //   quantity: 5,
        //   price: 104.2
        // }
    }
}
