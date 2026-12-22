package features.jvm.examples;

/**
 * A class is initialised (static fields set, static {} blocks run) once, the first time it's really USED:
 * creating an object, calling a static method, or reading a static field.
 *
 * These do NOT initialise it: declaring a variable of the type, Config.class, or reading a compile-time
 * constant (static final with a literal value), because javac copies the value into the calling class.
 */
public final class ClassInitialisationExample {

    static final class Config {
        static final int VERSION = 7;                    // a compile-time constant
        static String name = "live";

        static {
            System.out.println("[Config initialised]");
        }
    }

    public static void main(String[] args) {
        Config unused = null;
        System.out.println("declared: " + unused);       // declared: null
        System.out.println(Config.class.getSimpleName()); // Config
        System.out.println(Config.VERSION);              // 7
        System.out.println("now read a normal static field:");
        System.out.println(Config.name);                 // prints [Config initialised] first, then live
        System.out.println(Config.name);                 // live: it only happens once
    }
}
