package features.reflection.questions.answers;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Q7: A mini validation framework.
 *
 * This is how Jakarta Bean Validation (Hibernate Validator: @NotBlank, @Min, @Size) works. Annotations
 * DECLARE the rules on the fields, and one generic validator ENFORCES them for any class.
 *
 * Remember:
 * - Declarative rules (annotations) keep the validation logic out of every class, and make the rules
 *   visible where the data is defined.
 * - Collect ALL errors rather than stopping at the first one, so users can fix everything at once.
 * - In Spring, @Valid on a controller parameter triggers exactly this kind of validation automatically.
 */
public final class Q7 {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface NotBlank {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Min {
        long value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface MaxLength {
        int value();
    }

    static final class SignUp {
        @NotBlank
        @MaxLength(10)
        private final String username;

        @Min(18)
        private final int age;

        @NotBlank
        private final String email;

        SignUp(String username, int age, String email) {
            this.username = username;
            this.age = age;
            this.email = email;
        }
    }

    static List<String> validate(Object target) throws IllegalAccessException {
        List<String> errors = new ArrayList<>();
        for (Field field : target.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(target);
            String name = field.getName();

            if (field.isAnnotationPresent(NotBlank.class) && (value == null || value.toString().isBlank())) {
                errors.add(name + " must not be blank");
            }
            Min min = field.getAnnotation(Min.class);
            if (min != null && value instanceof Number n && n.longValue() < min.value()) {
                errors.add(name + " must be >= " + min.value() + " but was " + n);
            }
            MaxLength max = field.getAnnotation(MaxLength.class);
            if (max != null && value instanceof String s && s.length() > max.value()) {
                errors.add(name + " must be at most " + max.value() + " characters but was " + s.length());
            }
        }
        return errors;
    }

    public static void main(String[] args) throws IllegalAccessException {
        System.out.println("valid:   " + validate(new SignUp("alice", 30, "alice@example.com")));
        System.out.println("invalid: " + validate(new SignUp("averyveryverylongname", 16, " ")));
    }
}
