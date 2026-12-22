package features.jvm.examples;

/**
 * The class loader hierarchy: bootstrap (shows as null) -> platform -> app.
 *   bootstrap  the core: java.base (String, List...)
 *   platform   other JDK modules, such as java.sql
 *   app        your classes and libraries, from the classpath
 *
 * PARENT DELEGATION: a loader asks its parent first, and only looks itself if the parent can't find the class.
 * So nobody can replace java.lang.String with their own version, and core classes are loaded only once.
 */
public final class ClassLoaderExample {

    public static void main(String[] args) throws ClassNotFoundException {
        ClassLoader loader = ClassLoaderExample.class.getClassLoader();
        while (loader != null) {
            System.out.println(loader.getName());                       // app, then platform
            loader = loader.getParent();
        }
        System.out.println("bootstrap (null) loads String: " + (String.class.getClassLoader() == null)); // bootstrap (null) loads String: true
        System.out.println(Class.forName("java.sql.Driver").getClassLoader().getName()); // platform
    }
}
