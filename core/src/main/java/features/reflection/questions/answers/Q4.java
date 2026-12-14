package features.reflection.questions.answers;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;

/**
 * Q4: Private access with setAccessible.
 *
 * setAccessible(true) switches off Java's access checks for that one Field/Method/Constructor, so you
 * can read and write private fields.
 *
 * FINAL fields: older Java let you change those too. Since Java 26 (JEP 500), changing a final field
 * through reflection prints a warning, and a future release will block it unless the app is started
 * with --enable-final-field-mutation. "final" is meant to mean final.
 *
 * It FAILS for java.lang.String because of the MODULE SYSTEM (Java 9+). java.base doesn't "open" its
 * packages to your code, so deep reflection into JDK internals throws InaccessibleObjectException, unless
 * the app is started with --add-opens java.base/java.lang=ALL-UNNAMED. This "strong encapsulation" is
 * deliberate.
 *
 * Risky because: it breaks the class's invariants (encapsulation, OOP Q2). The private details can
 * change in any version without warning. Changing final fields can be invisible to code the JIT has
 * already optimised. And it's often a security problem.
 *
 * Remember:
 * - setAccessible is for frameworks (serialisation, dependency injection, test tools), not application code.
 * - If a library needs --add-opens to work, it's relying on JDK internals. That's a maintenance risk.
 * - Static final fields and record fields can't be changed this way, and other final fields soon won't be.
 */
public final class Q4 {

    static final class Secret {
        private String code = "original";

        String code() {
            return code;
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Secret secret = new Secret();
        Field field = Secret.class.getDeclaredField("code");
        field.setAccessible(true);
        System.out.println("read private field: " + field.get(secret));
        field.set(secret, "changed");
        System.out.println("after set():        " + secret.code());

        Field value = String.class.getDeclaredField("value");
        try {
            value.setAccessible(true);
        } catch (InaccessibleObjectException e) {
            System.out.println("String internals:   " + e.getClass().getSimpleName() + " (module java.base does not open java.lang)");
        }
    }
}
