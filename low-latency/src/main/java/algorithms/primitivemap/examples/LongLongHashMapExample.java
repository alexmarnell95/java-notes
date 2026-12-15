package algorithms.primitivemap.examples;

/**
 * Net position per instrument id, with no boxing: pre-size it, and use a reserved "missing" value.
 */
public final class LongLongHashMapExample {

    public static void main(String[] args) {
        long missing = Long.MIN_VALUE;
        LongLongHashMap positions = new LongLongHashMap(10_000, missing);   // pre-sized: no resizes later

        positions.put(42, 100);
        long current = positions.get(42);
        positions.put(42, (current == missing ? 0 : current) - 30);           // sell 30

        System.out.println("position in 42: " + positions.get(42));          // position in 42: 70
        System.out.println("position in 7: " + (positions.get(7) == missing ? "none" : positions.get(7)));   // none
    }
}
