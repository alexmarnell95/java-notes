package algorithms.tree.examples;

import java.util.TreeMap;

/**
 * TreeMap: the JDK's balanced (red-black) search tree. Everything is O(log n), and it answers questions about ORDER that a
 * HashMap can't. For more, see features/collections/examples/MapExample.
 *
 *   firstEntry, lastEntry      the smallest and largest key
 *   floorKey(x), lowerKey(x)       the closest key at or below x; strictly below
 *   ceilingKey(x), higherKey(x)    the closest key at or above x; strictly above
 *   headMap(x), tailMap(x)     keys < x; keys >= x. They're live views, not copies
 */
public final class TreeMapExample {

    public static void main(String[] args) {
        TreeMap<Integer, String> trains = new TreeMap<>();                // departure time -> destination
        trains.put(930, "York");
        trains.put(1015, "Leeds");
        trains.put(1200, "Hull");

        System.out.println(trains.firstEntry());                          // 930=York
        System.out.println(trains.ceilingKey(1000));                      // 1015: the next train from 10:00
        System.out.println(trains.floorKey(1000));                        // 930: the one just missed
        System.out.println(trains.ceilingKey(1015) + " " + trains.higherKey(1015)); // 1015 1200
        System.out.println(trains.headMap(1200));                         // {930=York, 1015=Leeds}
        System.out.println(trains.ceilingEntry(1300));                    // null: no more today
        System.out.println(trains.pollFirstEntry() + " left, next " + trains.firstKey()); // 930=York left, next 1015
    }
}
