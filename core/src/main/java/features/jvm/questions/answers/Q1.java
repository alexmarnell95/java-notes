package features.jvm.questions.answers;

/**
 * Q1: JDK, JRE, JVM, bytecode and the JIT.
 *
 * JVM: the virtual machine that runs bytecode. It's platform-specific; your bytecode isn't.
 * JRE: a JVM plus the standard library: enough to RUN Java. (No longer shipped separately since Java 11.)
 * JDK: a JRE plus the development tools: javac, jar, jcmd, jfr, jshell, javadoc...
 *
 * Hello.java --javac--> Hello.class (BYTECODE: portable instructions for a stack machine)
 *   --> class loader reads and verifies it (Q2)
 *   --> the INTERPRETER runs bytecode straight away, and PROFILES which methods are hot
 *   --> the JIT compiles hot methods to native code: C1 quickly, then C2 heavily optimised
 *       (inlining, escape analysis, loop unrolling), using that profile
 *   --> later calls run native code. If an assumption breaks (e.g. a new subclass is loaded),
 *       the method is DEOPTIMISED back to the interpreter.
 *
 * Remember:
 * - "Write once, run anywhere": bytecode is portable, and the JVM is what makes it run on each platform.
 * - Java is interpreted at first, then compiled. That's why benchmarks need WARM-UP (see JMH and
 *   low-latency/jit).
 * - `java Hello.java` (Java 11+) compiles and runs a single file in one step.
 */
public final class Q1 {

    public static void main(String[] args) {
        System.out.println("VM:      " + System.getProperty("java.vm.name"));
        System.out.println("version: " + Runtime.version());
        System.out.println("vendor:  " + System.getProperty("java.vendor"));
        System.out.println("home:    " + System.getProperty("java.home"));
    }
}
