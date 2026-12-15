package algorithms.mpscqueue.questions.answers;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Q2: Claiming slots with compare-and-set.
 *
 * Each producer first CLAIMS a unique sequence, then writes only its own slot:
 *     do {
 *         claimed = tail.get();
 *         if (claimed - head >= capacity) return false;          // full
 *     } while (!tail.compareAndSet(claimed, claimed + 1));        // nobody else can get this sequence
 *     buffer[claimed & mask] = element;                           // our slot, nobody else writes it
 * Two producers can't both win the CAS for sequence 7, so each slot has exactly one writer again.
 *
 * Why not tail.getAndIncrement()? It always succeeds, even when the queue is FULL: you'd claim a sequence
 * whose slot is still in use, and there's no way to give it back (other producers may already have
 * claimed later ones). A CAS lets you check "is there room?" and claim in one atomic step, or not claim
 * at all. (Unbounded linked queues CAN use getAndSet/getAndIncrement: Q4.)
 *
 * What the consumer still needs to know: tail now means CLAIMED, not WRITTEN. A producer can claim
 * sequence 7, get descheduled before writing slot 7, while another producer claims and writes 8. The
 * consumer must not read slot 7 just because tail > 7 (Q3).
 *
 * This demo replays that with a deterministic interleaving: two producers claim 0 and 1, but only the
 * second one has written its slot when the consumer looks.
 *
 * Remember:
 * - Multiple producers: CLAIM a sequence with CAS on tail, then write only that slot.
 * - Bounded queues use CAS (to check for space first); getAndIncrement can't be undone.
 * - After claiming, tail = claimed, not published: the consumer needs a per-slot signal (Q3).
 */
public final class Q2 {

    public static void main(String[] args) {
        AtomicLong tail = new AtomicLong();
        String[] buffer = new String[8];

        long claimA = tail.get();
        boolean aClaimed = tail.compareAndSet(claimA, claimA + 1);          // producer A claims 0...
        long claimB = tail.get();
        boolean bClaimed = tail.compareAndSet(claimB, claimB + 1);          // producer B claims 1
        boolean lateClaim = tail.compareAndSet(claimA, claimA + 1);         // a stale CAS for 0 fails
        System.out.println("A claimed " + claimA + ": " + aClaimed + ", B claimed " + claimB + ": " + bClaimed
                + ", a second claim of " + claimA + ": " + lateClaim);

        buffer[(int) claimB] = "B's message";                               // B writes its slot first
        System.out.println("tail is " + tail.get() + ", but slot 0 = " + buffer[0] + " and slot 1 = " + buffer[1]);
        System.out.println("-> a consumer trusting tail would read slot 0 too early (Q3 fixes this)");
        buffer[(int) claimA] = "A's message";                               // A finally writes slot 0
        System.out.println("later: slot 0 = " + buffer[0]);
        // A claimed 0: true, B claimed 1: true, a second claim of 0: false
        // tail is 2, but slot 0 = null and slot 1 = B's message
        // -> a consumer trusting tail would read slot 0 too early (Q3 fixes this)
        // later: slot 0 = A's message
    }
}
