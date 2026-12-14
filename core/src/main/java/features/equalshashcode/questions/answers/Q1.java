package features.equalshashcode.questions.answers;

/**
 * Q1: == vs equals().
 *
 * For objects, == asks "are these the SAME object?" (it compares references).
 * equals() asks "do these MEAN the same thing?", but only if the class overrides it.
 * If a class doesn't override equals(), it inherits Object.equals(), which is just ==.
 *
 * Remember:
 * - For primitives (int, double...), == compares values. For objects, == compares references.
 * - Always compare Strings with equals(), never ==.
 * - Integer x = 127, y = 127; x == y is true, but with 1000 it's false. Java caches Integer objects from
 *   -128 to 127, so small values happen to be the same object. Always use equals() on wrapper types
 *   (Integer, Long...).
 * - Objects.equals(a, b) is a null-safe version: true if both are null, false if only one is.
 */
public final class Q1 {

    static final class Dog { // doesn't override equals()
        private final String name;

        Dog(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "Dog(" + name + ")";
        }
    }

    @SuppressWarnings("StringOperationCanBeSimplified") // new String(...) is deliberate here
    public static void main(String[] args) {
        String s1 = new String("hello");
        String s2 = new String("hello");
        System.out.println("s1 == s2:      " + (s1 == s2));      // false: two different objects
        System.out.println("s1.equals(s2): " + s1.equals(s2));   // true: String overrides equals()

        Dog d1 = new Dog("Rex");
        Dog d2 = new Dog("Rex");
        System.out.println("d1.equals(d2): " + d1.equals(d2));   // false: Object.equals() is just ==
        System.out.println("d1.equals(d1): " + d1.equals(d1));   // true: same object

        Integer small1 = 127;
        Integer small2 = 127;
        Integer big1 = 1000;
        Integer big2 = 1000;
        System.out.println("127 == 127:    " + (small1 == small2)); // true (cached), but don't rely on it
        System.out.println("1000 == 1000:  " + (big1 == big2));     // false
        System.out.println("1000 equals:   " + big1.equals(big2));  // true
    }
}
