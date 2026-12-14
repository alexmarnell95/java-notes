package features.equalshashcode.questions.answers;

import java.util.HashSet;
import java.util.Set;

/**
 * Q4: Overriding equals without hashCode.
 *
 * Without hashCode(), each object keeps Object's default hash, which differs per object. Two "equal"
 * points almost always land in different buckets. The set looks in the wrong bucket, never calls
 * equals(), and decides the point isn't there.
 *
 * Remember:
 * - HashSet/HashMap check hashCode() FIRST to pick the bucket, and only then call equals() within it.
 *   If equal objects have different hashes, equals() never gets a chance.
 * - Symptoms: contains() and get() fail for objects you know you added, and duplicates appear in sets.
 * - Always override equals() and hashCode() together. Compiling with -Xlint:overrides (this project
 *   does) gives a warning if you forget.
 */
public final class Q4 {

    @SuppressWarnings("overrides") // deliberately broken: the warning is exactly what this question is about
    static final class PointWithoutHashCode {
        private final int x;
        private final int y;

        PointWithoutHashCode(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof PointWithoutHashCode other)) {
                return false;
            }
            return x == other.x && y == other.y;
        }
        // no hashCode()
    }

    public static void main(String[] args) {
        Set<PointWithoutHashCode> broken = new HashSet<>();
        broken.add(new PointWithoutHashCode(1, 2));
        System.out.println("broken contains: " + broken.contains(new PointWithoutHashCode(1, 2))); // false
        broken.add(new PointWithoutHashCode(1, 2));
        System.out.println("broken size:     " + broken.size()); // 2: a "duplicate"

        Set<Q3.Point> working = new HashSet<>();
        working.add(new Q3.Point(1, 2));
        System.out.println("Q3 contains:     " + working.contains(new Q3.Point(1, 2))); // true
        working.add(new Q3.Point(1, 2));
        System.out.println("Q3 size:         " + working.size()); // 1
    }
}
