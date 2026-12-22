package algorithms.queue.examples;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Two things built from queues and stacks.
 *
 * TWO STACKS MAKE A QUEUE: pouring one stack into another reverses it, so the oldest ends up on top. Only pour when `out` is
 * empty. O(1) AMORTISED: one poll may move many elements, but each is moved only once in its life, so it averages out.
 *
 * LAST-K WINDOW: a ring of the last k values plus a running total. The slot about to be overwritten holds the oldest value,
 * which is exactly the one to take off the total. O(1) per value, and no garbage.
 */
public final class QueueTricksExample {

    static final class TicketLine {
        private final Deque<String> in = new ArrayDeque<>();
        private final Deque<String> out = new ArrayDeque<>();

        void join(String name) {
            in.push(name);
        }

        String next() {
            if (out.isEmpty()) {
                while (!in.isEmpty()) {
                    out.push(in.pop());                  // reverses the order
                }
            }
            return out.isEmpty() ? null : out.pop();
        }
    }

    /** How many of the last k requests failed? */
    static final class RecentFailures {
        private final boolean[] ring;
        private int next;
        private int failures;

        RecentFailures(int k) {
            ring = new boolean[k];
        }

        int record(boolean failed) {
            if (ring[next]) {
                failures--;                              // the oldest is leaving
            }
            ring[next] = failed;                         // the newest takes its slot
            if (failed) {
                failures++;
            }
            next = (next + 1) % ring.length;
            return failures;
        }
    }

    public static void main(String[] args) {
        TicketLine line = new TicketLine();
        line.join("Ann");
        line.join("Ben");
        System.out.println(line.next());                 // Ann
        line.join("Cat");                                // goes into `in` while Ben is still in `out`
        System.out.println(line.next() + " " + line.next() + " " + line.next()); // Ben Cat null

        RecentFailures recent = new RecentFailures(3);
        for (boolean failed : new boolean[] {true, true, false, false, false}) {
            System.out.print(recent.record(failed) + " "); // 1 2 2 1 0
        }
        System.out.println();
    }
}
