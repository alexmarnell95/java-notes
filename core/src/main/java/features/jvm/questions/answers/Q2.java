package features.jvm.questions.answers;

/**
 * Q2: Class loading.
 *
 *   BOOTSTRAP loader  (shows as null)  core java.base classes: String, Object, List...
 *   PLATFORM loader                    other JDK modules: java.sql, java.xml...
 *   APP (system) loader                your classes, and the jars on the classpath
 *
 * PARENT DELEGATION: asked to load a class, a loader first asks its PARENT. Only if the parent can't
 * find it does the loader look itself. So core classes always come from the bootstrap loader, and you
 * can't replace java.lang.String with your own.
 *
 * Classes are loaded and INITIALISED lazily. Static initialisers run the first time the class is
 * actually USED: an instance is created, a static method is called, or a non-constant static field is
 * read. Declaring a variable of that type, or referencing Lazy.class, doesn't trigger it.
 *
 * Remember:
 * - Static initialisation happens once, is thread-safe, and happens on first use. The "holder class"
 *   idiom for lazy singletons relies on this.
 * - ClassNotFoundException = asked for by name (Class.forName) and not found.
 *   NoClassDefFoundError = it was there at compile time but is missing (or failed to initialise) at runtime.
 * - The same class loaded by two different loaders counts as two DIFFERENT classes. This causes
 *   confusing ClassCastExceptions in app servers and plugin systems.
 */
public final class Q2 {

    static final class Lazy {
        static {
            System.out.println("  Lazy's static initialiser ran");
        }

        static void hello() {
            System.out.println("  Lazy.hello()");
        }
    }

    public static void main(String[] args) throws ClassNotFoundException {
        System.out.println("String:     " + String.class.getClassLoader());
        System.out.println("Connection: " + Class.forName("java.sql.Connection").getClassLoader().getName());
        System.out.println("Q2:         " + Q2.class.getClassLoader().getName());

        System.out.println("declaring a variable...");
        Lazy notYet = null;
        System.out.println("referencing Lazy.class: " + Lazy.class.getSimpleName() + " (no init yet)");
        System.out.println("calling a static method...");
        Lazy.hello();                       // first use: initialiser runs now
        Lazy.hello();                       // only once
        System.out.println(notYet == null ? "done" : "");
    }
}
