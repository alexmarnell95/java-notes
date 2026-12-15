package features.memorymodel.questions.answers;

/**
 * Q3: Reordering: seeing the impossible.
 *
 * In any one-at-a-time interleaving, at least one write happens before both reads, so r1 == r2 == 0
 * "can't" happen. But it does. With plain fields, the CPU (and the JIT) may let each thread's LOAD run
 * before its own earlier STORE has become visible. On x86, each core puts its stores in a STORE BUFFER
 * and carries on, so both threads can read the other's variable while their own write is still in the
 * buffer. This is store->load reordering, the one kind x86 does. ARM and other CPUs reorder far more.
 *
 * With volatile x and y, the JMM forbids this result: volatile accesses are SEQUENTIALLY CONSISTENT
 * (they behave as one global order). On x86 the JIT puts a full fence (a locked instruction) after each
 * volatile store, which drains the store buffer before the load. That fence is why volatile writes cost
 * more than plain ones (varhandles shows cheaper, weaker alternatives).
 *
 * Each "round" here is coordinated with a volatile counter, so the two threads run the test lines at
 * almost the same moment. The count varies from run to run, and could even be 0 on some runs.
 *
 * Remember:
 * - Without happens-before, other threads may see your writes in a different ORDER, not just late.
 * - x86 reorders only a store followed by a load (to a different address). Code that "works on x86" can
 *   still break on ARM (Apple Silicon, Graviton...).
 * - volatile = sequentially consistent: no reordering between volatile accesses.
 */
public final class Q3 {

    static final int ROUNDS = 1_000_000;

    static int x;
    static int y;
    static int r1;
    static int r2;
    static volatile int vx;
    static volatile int vy;

    static volatile int round;
    static volatile int doneA;
    static volatile int doneB;

    static int run(boolean useVolatile) throws InterruptedException {
        round = 0;
        doneA = 0;
        doneB = 0;
        Thread a = new Thread(() -> {
            for (int i = 1; i <= ROUNDS; i++) {
                while (round != i) {
                    Thread.onSpinWait();
                }
                if (useVolatile) {
                    vx = 1;
                    r1 = vy;
                } else {
                    x = 1;
                    r1 = y;
                }
                doneA = i;
            }
        });
        Thread b = new Thread(() -> {
            for (int i = 1; i <= ROUNDS; i++) {
                while (round != i) {
                    Thread.onSpinWait();
                }
                if (useVolatile) {
                    vy = 1;
                    r2 = vx;
                } else {
                    y = 1;
                    r2 = x;
                }
                doneB = i;
            }
        });
        a.start();
        b.start();
        int bothZero = 0;
        for (int i = 1; i <= ROUNDS; i++) {
            x = 0;
            y = 0;
            vx = 0;
            vy = 0;
            round = i;                                   // go (and publishes the resets)
            while (doneA != i || doneB != i) {
                Thread.onSpinWait();
            }
            if (r1 == 0 && r2 == 0) {
                bothZero++;
            }
        }
        a.join();
        b.join();
        return bothZero;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.printf("plain fields:    r1 == r2 == 0 in %,d of %,d rounds%n", run(false), ROUNDS);
        System.out.printf("volatile fields: r1 == r2 == 0 in %,d of %,d rounds%n", run(true), ROUNDS);
        // plain fields:    r1 == r2 == 0 in 971,277 of 1,000,000 rounds  (most of them here: it varies a lot)
        // volatile fields: r1 == r2 == 0 in 0 rounds
    }
}
