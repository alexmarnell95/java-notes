package algorithms.mpscqueue.questions.answers;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Q4: An unbounded linked MPSC queue.
 *
 * Dmitry Vyukov's MPSC queue: a linked list with a dummy node.
 *   offer(e):  node = new Node(e)
 *              previous = tail.getAndSet(node)        // ONE atomic swap: we're now the tail
 *              previous.next = node   (release)       // link the old tail to us
 *   poll():    next = head.next   (acquire)           // head is a dummy; the first real node follows
 *              if next == null: empty (or a link isn't done yet)
 *              head = next; return next.value         // next becomes the new dummy
 * Producers never retry: getAndSet always succeeds, so offer is WAIT-FREE (lockfreestack Q2), with a
 * fixed number of steps, however many producers there are. (No CAS loop: getAndSet can't fail.)
 * The consumer is the only thread that touches head, so it needs no atomics at all.
 *
 * The "gap": between a producer's getAndSet and its previous.next = node, the node is the tail, but not
 * yet LINKED. If that producer is paused right there, the consumer sees next == null and must treat the
 * queue as (temporarily) empty, even though later producers may already have added nodes after it.
 * Everything behind the gap waits until the paused producer links its node. (The bounded queue in Q3
 * has the same issue: a claimed-but-unwritten slot.)
 *
 * Costs: a new Node per message (24+ bytes of garbage), and pointer chasing for the consumer. JCTools'
 * MpscUnboundedArrayQueue links ARRAYS of slots instead, to avoid both. Netty and Akka use designs like this.
 *
 * Remember:
 * - Vyukov MPSC: producers getAndSet(tail) then link previous.next. Wait-free producers, simple consumer.
 * - A producer paused between the swap and the link hides everything after it, briefly.
 * - Unbounded = a node per message (garbage) and no back-pressure. Bounded arrays are usually preferred.
 */
public final class Q4 {

    static final class LinkedMpscQueue<E> {
        static final class Node<E> {
            final E value;
            volatile Node<E> next;

            Node(E value) {
                this.value = value;
            }
        }

        private final AtomicReference<Node<E>> tail;
        private Node<E> head;                                   // consumer only

        LinkedMpscQueue() {
            Node<E> dummy = new Node<>(null);
            head = dummy;
            tail = new AtomicReference<>(dummy);
        }

        /** Any thread. Never fails, never retries. */
        void offer(E value) {
            Node<E> node = new Node<>(value);
            Node<E> previous = tail.getAndSet(node);           // 1. become the tail
            previous.next = node;                              // 2. link (volatile write = release)
        }

        /** Consumer only. */
        E poll() {
            Node<E> next = head.next;                          // volatile read = acquire
            if (next == null) {
                return null;                                   // empty, or a link not done yet
            }
            head = next;
            return next.value;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        LinkedMpscQueue<String> queue = new LinkedMpscQueue<>();
        queue.offer("a");
        queue.offer("b");
        System.out.println("single thread: " + queue.poll() + ", " + queue.poll() + ", " + queue.poll());

        // The gap, replayed by hand: producer X swaps the tail but hasn't linked yet; producer Y adds after it.
        LinkedMpscQueue<String> gapped = new LinkedMpscQueue<>();
        LinkedMpscQueue.Node<String> x = new LinkedMpscQueue.Node<>("x");
        LinkedMpscQueue.Node<String> previousOfX = gapped.tail.getAndSet(x);   // X: step 1 only
        gapped.offer("y");                                                      // Y: both steps (links after x)
        System.out.println("while X is paused before linking: poll() = " + gapped.poll() + " (y is stuck behind x)");
        previousOfX.next = x;                                                   // X: step 2
        System.out.println("after X links: poll() = " + gapped.poll() + ", then " + gapped.poll());

        int producers = 3;
        int perProducer = 2_000_000;
        LinkedMpscQueue<Integer> shared = new LinkedMpscQueue<>();
        Integer one = 1;
        for (int p = 0; p < producers; p++) {
            Thread.ofPlatform().start(() -> {
                for (int i = 0; i < perProducer; i++) {
                    shared.offer(one);
                }
            });
        }
        long received = 0;
        while (received < (long) producers * perProducer) {
            if (shared.poll() != null) {
                received++;
            } else {
                Thread.onSpinWait();
            }
        }
        System.out.printf("3 producers: received %,d of %,d%n", received, (long) producers * perProducer);
        // single thread: a, b, null
        // while X is paused before linking: poll() = null (y is stuck behind x)
        // after X links: poll() = x, then y
        // 3 producers: received 6,000,000 of 6,000,000
    }
}
