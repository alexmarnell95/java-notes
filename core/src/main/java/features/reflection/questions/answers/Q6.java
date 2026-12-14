package features.reflection.questions.answers;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

/**
 * Q6: A custom annotation.
 *
 * An annotation is declared with @interface. Its "methods" are its ATTRIBUTES, and each can have a
 * default. A single attribute named value() can be written without its name: @Command("run").
 *
 * The runner scans the class's methods, keeps those that have @Command, and calls them by the command
 * name. This is the same idea as JUnit finding @Test methods, or Spring finding @GetMapping methods.
 *
 * Remember:
 * - Attribute types are limited to: primitives, String, Class, enums, other annotations, and arrays of those.
 * - method.getAnnotation(Command.class) returns null if it's not there. isAnnotationPresent is a quick
 *   boolean check.
 * - Scan ONCE at startup and keep the results (here, a Map). Don't use reflection on every call.
 */
public final class Q6 {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Command {
        String name();

        String description() default "";
    }

    public static class Tools {
        @Command(name = "hello", description = "say hello")
        public String hello() {
            return "Hello!";
        }

        @Command(name = "time", description = "show the time")
        public String time() {
            return java.time.LocalTime.now().withNano(0).toString();
        }

        @Command(name = "dice")
        public String dice() {
            return "rolled " + (1 + (int) (Math.random() * 6));
        }

        public String notACommand() {
            return "never listed";
        }
    }

    static Map<String, Method> scan(Class<?> type) {
        Map<String, Method> commands = new TreeMap<>();
        Arrays.stream(type.getMethods())
                .filter(m -> m.isAnnotationPresent(Command.class))
                .sorted(Comparator.comparing(Method::getName))
                .forEach(m -> commands.put(m.getAnnotation(Command.class).name(), m));
        return commands;
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Tools tools = new Tools();
        Map<String, Method> commands = scan(Tools.class);

        System.out.println("available commands:");
        commands.forEach((name, m) -> System.out.printf("  %-6s %s%n", name, m.getAnnotation(Command.class).description()));

        for (String input : new String[] {"hello", "dice", "unknown"}) {
            Method m = commands.get(input);
            System.out.println(input + " -> " + (m == null ? "no such command" : m.invoke(tools)));
        }
    }
}
