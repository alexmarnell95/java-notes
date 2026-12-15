package features.jit.examples;

/**
 * Run this with the VM option -XX:+PrintCompilation (in IntelliJ: Run > Edit Configurations > VM options)
 * and look for "PrintCompilationExample::hot" in the output: tier 3 (C1), then tier 4 (C2).
 */
public final class PrintCompilationExample {

    static int hot(int x) {
        return x * 31 + 7;
    }

    public static void main(String[] args) {
        long sum = 0;
        for (int i = 0; i < 1_000_000; i++) {
            sum += hot(i);
        }
        System.out.println(sum);
    }
}
