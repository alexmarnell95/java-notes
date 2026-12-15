package features.gctuning.examples;

import java.lang.management.ManagementFactory;

/**
 * A typical set of JVM flags for a low-latency service, and how to see which flags a JVM was started with.
 *
 *   -Xms8g -Xmx8g                         fixed heap size
 *   -XX:+AlwaysPreTouch                   page faults at start-up, not later
 *   -XX:+UseZGC -XX:+ZGenerational        (or leave G1, the default)
 *   -Xlog:gc*,safepoint:file=gc.log:time,uptime,level,tags:filecount=10,filesize=50m
 *   -XX:+DisableExplicitGC                ignore System.gc() calls from libraries
 *   -XX:+HeapDumpOnOutOfMemoryError
 */
public final class ProductionFlagsExample {

    public static void main(String[] args) {
        System.out.println("this JVM was started with: " + ManagementFactory.getRuntimeMXBean().getInputArguments());
        System.out.println("max heap: " + Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB");
    }
}
