package features.cpucaches.examples;

import org.openjdk.jol.info.ClassLayout;

/**
 * Print an object's real memory layout with JOL: header, field order, padding and total size.
 */
public final class ObjectLayoutExample {

    static final class Point {
        int x;
        int y;
    }

    public static void main(String[] args) {
        System.out.println(ClassLayout.parseClass(Point.class).toPrintable());   // 12-byte header + 2 ints = 20 -> 24 bytes
    }
}
