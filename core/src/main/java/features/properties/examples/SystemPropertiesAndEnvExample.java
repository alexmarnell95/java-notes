package features.properties.examples;

/**
 * System properties (-Dkey=value, owned by the JVM) and environment variables (owned by the OS process).
 */
public final class SystemPropertiesAndEnvExample {

    public static void main(String[] args) {
        String javaVersion = System.getProperty("java.version");
        String port = System.getProperty("server.port", "8080");   // java -Dserver.port=9000 ...
        String home = System.getenv("HOME") != null ? System.getenv("HOME") : System.getenv("USERPROFILE");
        String region = System.getenv().getOrDefault("APP_REGION", "eu-west"); // default if unset

        System.out.println("java " + javaVersion + ", port " + port + ", home set: " + (home != null) + ", region " + region);
    }
}
