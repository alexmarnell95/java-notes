package features.reflection.examples;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * What a dependency-injection framework such as Spring does underneath: look at a constructor's parameter types,
 * build each of those first (recursively), then call it. Finished objects are kept, so each class is built once.
 *
 * The classes "in progress" are tracked so that a circle (A needs B, B needs A) gives a clear error, instead of
 * recursing until the stack overflows.
 */
public final class DependencyInjectionExample {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.CONSTRUCTOR)
    @interface Build {                                       // marks the constructor to use
    }

    record Engine() {
        @Build
        Engine {
        }
    }

    record Wheels() {
        @Build
        Wheels {
        }
    }

    record Car(Engine engine, Wheels wheels) {
        @Build
        Car {
        }
    }

    static final class Left {
        @Build
        Left(Right right) {
        }
    }

    static final class Right {
        @Build
        Right(Left left) {
        }
    }

    static final class Factory {
        private final Map<Class<?>, Object> finished = new HashMap<>();
        private final Set<Class<?>> inProgress = new LinkedHashSet<>();   // in order, for the error message

        <T> T get(Class<T> type) {
            Object existing = finished.get(type);
            if (existing != null) {
                return type.cast(existing);                  // a checked cast from Object to T
            }
            if (!inProgress.add(type)) {                     // false: already there, so we're going in a circle
                throw new IllegalStateException("circle: " + inProgress.stream().map(Class::getSimpleName)
                        .collect(Collectors.joining(" needs ")) + " needs " + type.getSimpleName());
            }
            try {
                Constructor<?> constructor = markedConstructor(type);
                Object[] arguments = new Object[constructor.getParameterCount()];
                for (int i = 0; i < arguments.length; i++) {
                    arguments[i] = get(constructor.getParameterTypes()[i]);   // build what it needs first
                }
                constructor.setAccessible(true);             // these ones aren't public
                T made = type.cast(constructor.newInstance(arguments));
                finished.put(type, made);
                return made;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("can't build " + type.getSimpleName(), e);
            } finally {
                inProgress.remove(type);
            }
        }

        private static Constructor<?> markedConstructor(Class<?> type) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                if (constructor.isAnnotationPresent(Build.class)) {
                    return constructor;
                }
            }
            throw new IllegalStateException("no @Build constructor in " + type.getSimpleName());
        }
    }

    public static void main(String[] args) {
        Factory factory = new Factory();
        Car car = factory.get(Car.class);
        System.out.println(car);                                     // Car[engine=Engine[], wheels=Wheels[]]
        System.out.println(factory.get(Car.class) == car);           // true: built once
        System.out.println(factory.get(Engine.class) == car.engine()); // true: the same one it was given
        try {
            factory.get(Left.class);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());                      // circle: Left needs Right needs Left
        }
    }
}
