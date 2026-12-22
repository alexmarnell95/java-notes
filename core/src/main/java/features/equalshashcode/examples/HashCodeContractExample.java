package features.equalshashcode.examples;

import java.util.HashMap;
import java.util.Map;

/**
 * hashCode() turns an object into an int, which HashMap and HashSet use to choose a bucket. They then use
 * equals() to find the exact match among the few objects in that bucket.
 *
 * The contract:
 * 1. Equal objects MUST have the same hash code.
 * 2. Unequal objects MAY share a hash code (a "collision"): slower, but still correct.
 * 3. An object's hash code must stay the same while the fields used by equals() don't change.
 *
 * equals() itself must be reflexive (a = a), symmetric (a = b means b = a), transitive (a = b and b = c means
 * a = c), consistent, and return false for null.
 */
public final class HashCodeContractExample {

    public static void main(String[] args) {
        String a = new String("cat");
        String b = new String("cat");
        System.out.println(a.hashCode() == b.hashCode());   // true: rule 1

        System.out.println("Ea".hashCode() + " " + "FB".hashCode()); // 2236 2236: a collision
        System.out.println("Ea".equals("FB"));              // false: rule 2, still different

        Map<String, Integer> map = new HashMap<>();
        map.put("Ea", 1);
        map.put("FB", 2);                                   // same bucket, but equals() keeps them apart
        System.out.println(map.get("Ea") + " " + map.get("FB")); // 1 2
    }
}
