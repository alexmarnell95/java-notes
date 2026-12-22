package features.jvm.examples;

/**
 * What the names mean:
 *   JVM  the program that runs bytecode
 *   JRE  the JVM + the standard library: enough to RUN Java
 *   JDK  the JRE + tools (javac, jcmd, jshell...): needed to WRITE Java
 *
 * From source to CPU:
 *   1. javac compiles Hello.java to Hello.class: BYTECODE, the same on every operating system.
 *   2. The JVM loads the class the first time it's used, and verifies it's safe.
 *   3. The INTERPRETER runs the bytecode one instruction at a time: starts at once, but slow.
 *   4. The JIT (just-in-time) compiler turns "hot" methods, the ones that run a lot, into machine code.
 * That's why Java programs get faster as they warm up.
 */
public final class JvmBasicsExample {

    static long mix(long x) {
        return (x * 31) ^ (x >>> 7);
    }

    public static void main(String[] args) {
        System.out.println("Java " + Runtime.version().feature());
        System.out.println(System.getProperty("java.vm.name") + ", " + System.getProperty("java.vendor"));
        System.out.println(System.getProperty("java.vm.info"));     // e.g. "mixed mode": interpreter + JIT

        long result = 1;
        for (int round = 1; round <= 5; round++) {                  // warm-up: later rounds are usually faster
            long start = System.nanoTime();
            for (int i = 0; i < 20_000; i++) {
                result = mix(result);
            }
            System.out.println("round " + round + ": " + (System.nanoTime() - start) / 1_000 + " us");
        }
        System.out.println("used the result: " + (result != 1));    // used the result: true (or the JIT might remove the loop)
    }
}
