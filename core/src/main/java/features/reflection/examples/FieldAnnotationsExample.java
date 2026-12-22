package features.reflection.examples;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Annotations on FIELDS, read together with each field's value: the idea behind validation frameworks such as
 * Hibernate Validator. For each field: which annotations does it have, and does its value obey them?
 */
public final class FieldAnnotationsExample {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Required {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Between {
        double low();

        double high();
    }

    static final class Recipe {
        @Required
        private final String title;
        @Between(low = 1, high = 12)
        private final int servings;
        private final String notes;                         // no annotation: anything goes

        Recipe(String title, int servings, String notes) {
            this.title = title;
            this.servings = servings;
            this.notes = notes;
        }

        String notes() {
            return title + servings + notes;
        }
    }

    static List<String> problems(Object target) throws IllegalAccessException {
        List<String> problems = new ArrayList<>();
        for (Field field : target.getClass().getDeclaredFields()) {
            field.setAccessible(true);                      // the fields are private
            Object value = field.get(target);               // an int comes back as an Integer
            if (field.isAnnotationPresent(Required.class) && value == null) {
                problems.add(field.getName() + " is required");
            }
            Between between = field.getAnnotation(Between.class);
            if (between != null && value instanceof Number n
                    && (n.doubleValue() < between.low() || n.doubleValue() > between.high())) {
                problems.add(field.getName() + " should be " + between.low() + " to " + between.high() + ", was " + n);
            }
        }
        return problems;                                    // all of them, rather than stopping at the first
    }

    public static void main(String[] args) throws IllegalAccessException {
        System.out.println(problems(new Recipe("Soup", 4, null)));  // []
        System.out.println(problems(new Recipe(null, 50, null)));   // [title is required, servings should be 1.0 to 12.0, was 50]
    }
}
