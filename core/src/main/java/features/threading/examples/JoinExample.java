package features.threading.examples;

/**
 * join(): wait for a thread to finish. Everything it wrote is visible afterwards.
 */
public final class JoinExample {

    static int result; // written by the worker, read by main after join

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            int sum = 0;
            for (int i = 1; i <= 100; i++) {
                sum += i;
            }
            result = sum;
        });
        worker.start();
        worker.join();                         // blocks until worker finishes
        System.out.println("result = " + result); // 5050, guaranteed visible
    }
}
