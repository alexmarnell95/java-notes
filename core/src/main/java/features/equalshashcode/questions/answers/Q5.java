package features.equalshashcode.questions.answers;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Q5: Changing an object inside a HashSet.
 *
 * The set put the point in a bucket based on its hash AT THE TIME IT WAS ADDED. setX() changes the hash,
 * but the point stays in its old bucket. contains() and remove() now look in the new bucket, find
 * nothing, and give up. The object is still in the set (size 1, and iterating shows it), but it can no
 * longer be found or removed.
 *
 * Remember:
 * - Never change a field used by equals()/hashCode() while the object is in a HashSet, or is a key in a
 *   HashMap.
 * - The best fix is to make such objects IMMUTABLE: final fields, no setters (or use a record, Q6).
 *   String, Integer and records are all immutable, which is why they make safe keys.
 * - If you must change one: remove it, change it, then add it back.
 */
public final class Q5 {

    static final class MutablePoint {
        private int x;
        private final int y;

        MutablePoint(int x, int y) {
            this.x = x;
            this.y = y;
        }

        void setX(int x) {
            this.x = x;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof MutablePoint other)) {
                return false;
            }
            return x == other.x && y == other.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "MutablePoint(" + x + ", " + y + ")";
        }
    }

    public static void main(String[] args) {
        MutablePoint point = new MutablePoint(1, 2);
        Set<MutablePoint> set = new HashSet<>();
        set.add(point);
        System.out.println("before: contains = " + set.contains(point)); // true

        point.setX(99);
        System.out.println("after:  contains = " + set.contains(point)); // false: looks in the wrong bucket
        System.out.println("remove worked?     " + set.remove(point));   // false
        System.out.println("but it's still in: " + set + ", size " + set.size());
    }
}
