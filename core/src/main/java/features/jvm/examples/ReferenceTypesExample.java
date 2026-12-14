package features.jvm.examples;

import java.lang.ref.SoftReference;
import java.lang.ref.WeakReference;

/**
 * Strong, soft and weak references: how strongly a reference keeps its object alive.
 */
public final class ReferenceTypesExample {

    public static void main(String[] args) {
        Object strong = new Object();                                   // kept alive while referenced
        SoftReference<byte[]> soft = new SoftReference<>(new byte[1024]); // cleared only under memory pressure
        WeakReference<Object> weak = new WeakReference<>(new Object());  // cleared at the next GC

        System.gc();
        System.out.println("strong alive: " + (strong != null));
        System.out.println("soft alive:   " + (soft.get() != null));   // usually still true
        System.out.println("weak alive:   " + (weak.get() != null));   // usually false now
    }
}
