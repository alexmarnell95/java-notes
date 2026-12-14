package features.equalshashcode.questions.answers;

/**
 * Q2: What hashCode() is for.
 *
 * Hash-based collections (HashMap, HashSet) use hashCode() to decide which "bucket" to put an object in.
 * To find an object, they work out its hash, go straight to that bucket, and only then call equals() on
 * the few objects in it. That's what makes lookups fast, close to O(1) instead of scanning everything.
 *
 * Remember:
 * - THE hashCode CONTRACT:
 *   1. If a.equals(b), then a.hashCode() == b.hashCode().   <- the one that matters most
 *   2. Calling hashCode() repeatedly on an unchanged object returns the same value (within one run).
 *   3. Unequal objects MAY share a hash code (a "collision"). That's allowed, just slower if it
 *      happens a lot.
 *   So equal hashes do NOT mean equal objects, but different hashes DO mean different objects.
 * - THE equals CONTRACT: reflexive (a.equals(a)); symmetric (a.equals(b) iff b.equals(a));
 *   transitive (a=b and b=c means a=c); consistent (same answer each time); and a.equals(null) is false.
 * - So whenever you override equals(), override hashCode() too, using the same fields (see Q4).
 */
public final class Q2 {

    public static void main(String[] args) {
        String a = "hello";
        String b = "hel" + "lo".toLowerCase(); // built at runtime, so a different object from a
        System.out.println("equal strings, equal hashes: " + a.hashCode() + " / " + b.hashCode());

        // A collision: different strings, same hash code. Allowed by the contract.
        System.out.println("\"Aa\".hashCode() = " + "Aa".hashCode()); // 2112
        System.out.println("\"BB\".hashCode() = " + "BB".hashCode()); // 2112
        System.out.println("\"Aa\".equals(\"BB\") = " + "Aa".equals("BB")); // false
    }
}
