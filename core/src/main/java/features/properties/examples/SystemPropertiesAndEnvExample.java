package features.properties.examples;

/**
 * Two sources of settings from outside the program:
 *
 *   System properties        belong to this JVM. Set with java -Dkey=value (BEFORE the class or jar name), or
 *                            System.setProperty. Can be changed. Named like.this
 *   Environment variables    belong to the process, and come from the operating system. Read-only in Java.
 *                            Passed on to child processes. Named LIKE_THIS
 *
 * Both give null for a missing name.
 */
public final class SystemPropertiesAndEnvExample {

    public static void main(String[] args) {
        System.out.println("java " + System.getProperty("java.version") + " on " + System.getProperty("os.arch"));
        System.out.println("separator: " + System.getProperty("file.separator")); // \ on Windows, / elsewhere

        System.setProperty("demo.colour", "green");
        System.out.println(System.getProperty("demo.colour"));             // green
        System.out.println(System.getProperty("demo.size"));               // null
        System.out.println(System.getProperty("demo.size", "medium"));     // medium

        String home = System.getenv("HOME") != null ? System.getenv("HOME") : System.getenv("USERPROFILE");
        System.out.println("home set: " + (home != null));                 // home set: true
        System.out.println(System.getenv("DEMO_REGION"));                  // null
        System.out.println(System.getenv().getOrDefault("DEMO_REGION", "eu-west")); // eu-west: getenv() is a Map
        try {
            System.getenv().put("DEMO_REGION", "us");
        } catch (UnsupportedOperationException e) {
            System.out.println("environment is read-only");                // environment is read-only
        }
    }
}
