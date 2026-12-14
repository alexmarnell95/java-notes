package features.jvm.examples;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;

/**
 * See which flags this JVM was started with, and its uptime and pid.
 * Try running with: -Xmx256m -XX:+UseZGC -Dmy.setting=1
 */
public final class JvmArgumentsExample {

    public static void main(String[] args) {
        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        System.out.println("pid:       " + ProcessHandle.current().pid());
        System.out.println("uptime:    " + runtime.getUptime() + " ms");
        System.out.println("JVM flags: " + runtime.getInputArguments());
        System.out.println("vm:        " + runtime.getVmName() + " " + runtime.getVmVersion());
    }
}
