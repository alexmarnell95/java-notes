package features.threading.examples;

/**
 * Ways to create and start a thread. Always call start(), never run().
 */
public final class CreatingThreadsExample {

    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> System.out.println("running in " + Thread.currentThread().getName());

        Thread platform = new Thread(task, "platform-1");                    // classic
        Thread builder = Thread.ofPlatform().name("built-1").unstarted(task); // builder (Java 21+)
        Thread daemon = new Thread(task, "daemon-1");
        daemon.setDaemon(true);                                              // won't keep the JVM alive

        platform.start();
        builder.start();
        daemon.start();
        Thread virtual = Thread.ofVirtual().name("virtual-1").start(task);   // virtual thread (Java 21+)

        platform.join();
        builder.join();
        daemon.join();
        virtual.join();
    }
}
