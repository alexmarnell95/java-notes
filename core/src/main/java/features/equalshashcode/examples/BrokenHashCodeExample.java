package features.equalshashcode.examples;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Two ways to lose an object in a HashSet or HashMap:
 * 1. Override equals() but not hashCode(): equal objects get different hash codes, so the set looks in the
 *    wrong bucket and never calls equals().
 * 2. Change a field used by hashCode() after adding the object: it's still in the bucket for its OLD hash.
 *
 * Avoid both: override the two together, and use immutable objects (records, String) as keys.
 * If a key has to change, remove it first, change it, then add it back.
 */
public final class BrokenHashCodeExample {

    @SuppressWarnings("overrides")                         // javac -Xlint warns about exactly this mistake
    static final class NoHashCode {
        private final String code;

        NoHashCode(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof NoHashCode other && code.equals(other.code);
        }
        // hashCode() missing: Object's version gives (almost always) a different number for each object
    }

    static final class Tag {
        private String label;                              // mutable, and used by hashCode: dangerous

        Tag(String label) {
            this.label = label;
        }

        void rename(String newLabel) {
            label = newLabel;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Tag other && label.equals(other.label);
        }

        @Override
        public int hashCode() {
            return Objects.hash(label);
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static void main(String[] args) {
        Set<NoHashCode> codes = new HashSet<>();
        codes.add(new NoHashCode("X1"));
        codes.add(new NoHashCode("X1"));
        System.out.println(new NoHashCode("X1").equals(new NoHashCode("X1"))); // true
        System.out.println(codes.size());                         // 2: the duplicate got in
        System.out.println(codes.contains(new NoHashCode("X1"))); // false: looked in the wrong bucket

        Set<Tag> tags = new HashSet<>();
        Tag tag = new Tag("draft");
        tags.add(tag);
        tag.rename("final");
        System.out.println(tags);                          // [final]: it's in there...
        System.out.println(tags.contains(tag));            // false: ...but can't be found
        System.out.println(tags.remove(tag));              // false: or removed

        Set<Tag> fixed = new HashSet<>();
        Tag safe = new Tag("draft");
        fixed.add(safe);
        fixed.remove(safe);                                // remove, change, add back
        safe.rename("final");
        fixed.add(safe);
        System.out.println(fixed.contains(safe));          // true
    }
}
