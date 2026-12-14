package features.threading.questions.answers;

/**
 * Q1: Creating and starting threads.
 *
 * start() creates a NEW thread and runs run() on it. Calling run() directly just runs the code on the
 * CURRENT thread, like any other method call: no new thread at all.
 *
 * Prefer Runnable (or a lambda) over extending Thread: it separates the TASK from the thread that runs
 * it, leaves your class free to extend something else, and the same Runnable can later be handed to an
 * executor (see concurrency).
 *
 * Remember:
 * - start() = new thread. run() = same thread. Calling start() twice throws IllegalThreadStateException.
 * - Name your threads (new Thread(task, "name")). It makes logs and thread dumps far easier to read.
 * - The JVM exits when all NON-DAEMON threads have finished. setDaemon(true) (before start) marks a
 *   background thread that shouldn't keep the JVM alive.
 * - The order in which started threads run isn't guaranteed.
 */
public final class Q1 {

    static final class MyThread extends Thread {
        MyThread() {
            super("extends-Thread");
        }

        @Override
        public void run() {
            System.out.println("hello from " + Thread.currentThread().getName());
        }
    }

    static final class MyTask implements Runnable {
        @Override
        public void run() {
            System.out.println("hello from " + Thread.currentThread().getName());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread a = new MyThread();
        Thread b = new Thread(new MyTask(), "runnable");
        Thread c = new Thread(() -> System.out.println("hello from " + Thread.currentThread().getName()), "lambda");
        a.start();
        b.start();
        c.start();
        a.join();
        b.join();
        c.join();

        Thread d = new Thread(new MyTask(), "never-started");
        d.run(); // NOT a new thread: prints "main"
    }
}
