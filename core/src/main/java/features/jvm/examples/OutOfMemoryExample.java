package features.jvm.examples;

/**
 * Two memory areas, two errors:
 *   StackOverflowError  one thread's STACK is full: too many nested calls, usually endless recursion
 *   OutOfMemoryError    the HEAP is full of objects that are still in use, so the GC can't free them
 *
 * Don't catch these in real code. After an OutOfMemoryError other threads may be broken too: let the program
 * stop and restart it (-XX:+ExitOnOutOfMemoryError). Here they're caught only to show them.
 */
public final class OutOfMemoryExample {

    private static int calls;

    static int endless(int n) {
        calls++;
        return endless(n + 1) + 1;                               // no base case
    }

    public static void main(String[] args) {
        try {
            endless(0);
        } catch (StackOverflowError e) {
            System.out.println("stack full after thousands of calls: " + (calls > 1_000)); // stack full after thousands of calls: true
        }
        try {
            long[] tooBig = new long[Integer.MAX_VALUE];         // one array bigger than this heap or array limit
            System.out.println(tooBig.length);
        } catch (OutOfMemoryError e) {
            System.out.println("OutOfMemoryError: " + e.getMessage()); // OutOfMemoryError: Requested array size exceeds VM limit
        }
        // Filling the heap bit by bit gives the usual message, "Java heap space": see ChildJvmExample.
    }
}
