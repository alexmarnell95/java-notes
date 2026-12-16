package features.keywords.examples;

import java.lang.reflect.Field;

/**
 * A class declared inside another is either:
 * - a STATIC NESTED class: just a normal class that lives inside another for organisation (and can see
 *   its private members). Create it with new Outer.Nested().
 * - an INNER class (no static): every instance is tied to an instance of the outer class, and can use
 *   its fields directly. Create it with outer.new Inner(). If it uses the outer object, the compiler
 *   adds a hidden field (this$0) pointing at it.
 *
 * Why it matters: that hidden reference keeps the WHOLE outer object alive as long as the inner object
 * lives. Hand an inner object to a cache, a listener list or another thread, and the outer object
 * (and everything it holds) can never be garbage collected: a classic memory leak.
 *
 * Rule: make nested classes static unless they really need the outer instance (an iterator over the
 * outer collection is the typical case that does). Since Java 18, javac leaves out this$0 when an inner
 * class never uses the outer object, but don't rely on that: say what you mean with static.
 * Anonymous classes and lambdas follow the same idea: they capture `this` only if they use it.
 */
public final class StaticNestedClassExample {

    private final String name = "report";
    private final byte[] bigData = new byte[10_000_000];      // what a leak would keep alive

    /** Doesn't need the outer object: static. */
    static final class Summary {
        final int lines;

        Summary(int lines) {
            this.lines = lines;
        }
    }

    /** Uses the outer object's fields: an inner class, with a hidden reference to it. */
    final class Printer {
        String print() {
            return name + " (" + bigData.length + " bytes)";        // StaticNestedClassExample.this.name
        }
    }

    static void showFields(Class<?> type) {
        StringBuilder fields = new StringBuilder();
        for (Field field : type.getDeclaredFields()) {
            fields.append(' ').append(field.getName());
        }
        System.out.println(type.getSimpleName() + " fields:" + fields);
    }

    public static void main(String[] args) {
        Summary summary = new Summary(42);                           // no outer object needed
        StaticNestedClassExample report = new StaticNestedClassExample();
        Printer printer = report.new Printer();                      // needs an outer object
        System.out.println(summary.lines + ", " + printer.print());
        showFields(Summary.class);
        showFields(Printer.class);
        // 42, report (10000000 bytes)
        // Summary fields: lines
        // Printer fields: this$0      <- the hidden reference: keeps `report` and its 10 MB alive
    }
}
