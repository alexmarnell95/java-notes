package features.threading.examples;

import java.util.List;

/**
 * Ways to create and start a thread.
 *
 * start() creates a new thread, which then calls run(). Calling run() yourself is an ordinary method call: it
 * runs on YOUR thread, and nothing happens in parallel. A thread can only be started once.
 *
 * Prefer passing a Runnable (usually a lambda) over extending Thread: it separates the work from how it's
 * run, so the same task also works in a thread pool, and your class can still extend something else.
 */
public final class CreatingThreadsExample {

    static final class Greeter extends Thread {                              // possible, but not recommended
        @Override
        public void run() {
            System.out.println("Greeter in " + getName());
        }
    }

    static final class Printer implements Runnable {                         // better: a task, not a thread
        @Override
        public void run() {
            System.out.println("Printer in " + Thread.currentThread().getName());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> System.out.println("lambda in " + Thread.currentThread().getName());

        Thread extended = new Greeter();                                     // default name: Thread-0
        Thread withRunnable = new Thread(new Printer(), "printer-1");        // the second argument names it
        Thread builder = Thread.ofPlatform().name("built-1").unstarted(task); // builder (Java 21+)
        Thread daemon = new Thread(task, "daemon-1");
        daemon.setDaemon(true);                                              // won't keep the JVM alive

        for (Thread thread : List.of(extended, withRunnable, builder, daemon)) {
            thread.start();
            thread.join();                                                   // one at a time, to keep the output in order
        }
        Thread.ofVirtual().name("virtual-1").start(task).join();             // virtual thread (Java 21+)

        new Thread(task, "never-started").run();                             // lambda in main: no new thread!
    }
}
