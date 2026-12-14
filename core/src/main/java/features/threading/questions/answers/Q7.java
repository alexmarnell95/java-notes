package features.threading.questions.answers;

/**
 * Q7: wait and notifyAll.
 *
 * wait() releases the lock and sleeps until notified. notifyAll() wakes every thread waiting on that
 * object. They wake one at a time, as each re-acquires the lock, and each must re-check its condition.
 *
 * Why in a LOOP: a thread can wake without the condition being true. Wake-ups can be SPURIOUS (they
 * really do happen), or another thread may have grabbed the message first. So always:
 * while (!condition) wait();
 *
 * Why inside SYNCHRONIZED: the check and the wait must be one atomic step, or a notify could arrive
 * between them and be missed for ever. Java enforces this: calling wait/notify without holding the lock
 * throws IllegalMonitorStateException.
 *
 * Remember:
 * - Pattern: synchronized (lock) { while (!condition) lock.wait(); ...act...; lock.notifyAll(); }
 * - Prefer notifyAll() to notify(). notify() wakes one arbitrary thread, which might be the wrong kind
 *   (another producer instead of a consumer).
 * - In real code, use BlockingQueue (concurrency) instead. This is how it works underneath.
 */
public final class Q7 {

    static final class Mailbox {
        private String message;   // null = empty

        synchronized void put(String newMessage) throws InterruptedException {
            while (message != null) {
                wait();           // full: wait for take()
            }
            message = newMessage;
            notifyAll();          // wake any waiting consumer
        }

        synchronized String take() throws InterruptedException {
            while (message == null) {
                wait();           // empty: wait for put()
            }
            String taken = message;
            message = null;
            notifyAll();          // wake any waiting producer
            return taken;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Mailbox mailbox = new Mailbox();
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    mailbox.put("message " + i);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    System.out.println("received " + mailbox.take());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
    }
}
