package features.properties.questions.answers;

/**
 * Q3: System properties and environment variables.
 *
 * SYSTEM PROPERTIES belong to the JVM. They're set with -Dkey=value on the command line
 * (java -Dserver.port=9000 -jar app.jar) or with System.setProperty, and they can be changed at runtime.
 * The JVM also provides standard ones (java.version, user.home, os.name, ...).
 * ENVIRONMENT VARIABLES belong to the OS process. They're set by the shell, a container or CI, and are
 * read-only from Java.
 *
 * Remember:
 * - System.getProperty(key, default) and System.getenv(name): both return null when missing.
 * - Environment variables are the standard way to configure apps in containers (the "12-factor app"),
 *   and are where secrets usually come from. Never hard-code secrets in properties files.
 * - Env var names are usually UPPER_SNAKE_CASE (SERVER_PORT). Map them to property names when layering (Q6).
 * - In Gradle, pass system properties to a run with: tasks.withType<JavaExec> { systemProperty(...) }.
 */
public final class Q3 {

    public static void main(String[] args) {
        for (String key : new String[] {"java.version", "user.home", "os.name"}) {
            System.out.println(key + " = " + System.getProperty(key));
        }
        System.out.println("line.separator length = " + System.lineSeparator().length() + " (2 on Windows, 1 elsewhere)");

        String path = System.getenv("PATH");
        System.out.println("PATH is set: " + (path != null));
        System.out.println("NOT_A_REAL_VAR = " + System.getenv("NOT_A_REAL_VAR"));      // null

        System.setProperty("app.mode", "test");
        System.out.println("app.mode = " + System.getProperty("app.mode"));
        System.out.println("app.region = " + System.getProperty("app.region", "eu-west")); // default
    }
}
