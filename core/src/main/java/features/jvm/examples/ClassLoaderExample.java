package features.jvm.examples;

/**
 * The class loader hierarchy: bootstrap (shows as null) -> platform -> app.
 */
public final class ClassLoaderExample {

    public static void main(String[] args) {
        ClassLoader loader = ClassLoaderExample.class.getClassLoader();
        while (loader != null) {
            System.out.println(loader.getName() + " (" + loader.getClass().getSimpleName() + ")");
            loader = loader.getParent();
        }
        System.out.println("bootstrap (null) loads String: " + (String.class.getClassLoader() == null));
    }
}
