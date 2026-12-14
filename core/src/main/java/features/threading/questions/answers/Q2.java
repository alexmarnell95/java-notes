package features.threading.questions.answers;

/**
 * Q2: Thread states.
 *
 *   NEW            created, start() not called yet
 *   RUNNABLE       running, or ready to run and waiting for a CPU
 *   BLOCKED        waiting to ENTER a synchronized block that another thread holds
 *   WAITING        waiting with no time limit: wait(), join(), LockSupport.park()
 *   TIMED_WAITING  waiting with a time limit: sleep(ms), wait(ms), join(ms)
 *   TERMINATED     run() has finished (normally or with an exception)
 *
 * Remember:
 * - BLOCKED is specifically about synchronized monitors. Waiting on a ReentrantLock shows as WAITING,
 *   because it uses park().
 * - A thread can't be restarted once TERMINATED.
 * - Thread dumps (jstack <pid>, or jcmd <pid> Thread.print) show every thread's state. That's the first
 *   tool to reach for when something hangs.
 */
public final class Q2 {

    public static void main(String[] args) throws InterruptedException {
        Thread sleeper = new Thread(() -> {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "sleeper");

        System.out.println("before start: " + sleeper.getState());   // NEW
        sleeper.start();
        Thread.sleep(50);
        System.out.println("while asleep: " + sleeper.getState());   // TIMED_WAITING
        sleeper.join();
        System.out.println("after join:   " + sleeper.getState());   // TERMINATED
    }
}
