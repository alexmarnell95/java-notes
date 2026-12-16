package features.keywords.examples;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * native: the method has no Java body. It's implemented in C or C++ (or another native language), and
 * the JVM finds it through JNI (the Java Native Interface) in a library loaded with System.loadLibrary.
 *
 * Where you see it: inside the JDK, for things Java can't do by itself: talking to the OS, the hardware
 * or the JVM's internals. Object.hashCode, Object.getClass, Thread.currentThread and System.nanoTime are
 * native (some are "intrinsics": the JIT replaces the call with a few machine instructions).
 *
 * When you'd write one: almost never. JNI needs C code, a compiled library per platform, and a crash
 * in native code takes down the whole JVM. The modern replacement is the Foreign Function & Memory API
 * (java.lang.foreign): call C functions from plain Java, with no C glue code. It's a preview feature in
 * Java 21 and final from Java 22. Libraries such as Netty, Agrona and Chronicle use native code or
 * Unsafe-style access for you.
 *
 * This example lists some native methods in the JDK, then declares its own native method without
 * providing a library, to show what happens.
 */
public final class NativeExample {

    /** Declared, but no library implements it. */
    static native long nativeAdd(long a, long b);

    public static void main(String[] args) {
        StringBuilder natives = new StringBuilder();
        for (Method method : Object.class.getDeclaredMethods()) {
            if (Modifier.isNative(method.getModifiers())) {
                natives.append(' ').append(method.getName());
            }
        }
        System.out.println("native methods in Object:" + natives);
        try {
            nativeAdd(1, 2);
        } catch (UnsatisfiedLinkError e) {
            System.out.println("calling nativeAdd: UnsatisfiedLinkError (no native library provides it)");
        }
        // native methods in Object: wait0 hashCode getClass clone notify notifyAll   (the order and list vary by Java version)
        // calling nativeAdd: UnsatisfiedLinkError (no native library provides it)
    }
}
