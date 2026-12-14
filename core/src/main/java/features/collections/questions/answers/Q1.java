package features.collections.questions.answers;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Q1: List, Set, Map and Queue.
 *
 * LIST:  ordered, indexed, allows duplicates.        e.g. the songs in a playlist
 * SET:   no duplicates.                              e.g. the unique visitors to a site
 * MAP:   key -> value pairs, with unique keys.       e.g. username -> account
 * QUEUE: holds elements waiting to be processed, usually first in, first out. e.g. print jobs
 *
 * Remember:
 * - List, Set and Queue extend Collection. Map does NOT: it's a separate hierarchy, because its elements
 *   are pairs.
 * - Declare variables by interface and choose the implementation once: List<String> x = new ArrayList<>();
 * - Default choices: ArrayList, HashSet, HashMap, ArrayDeque. Switch only when you need something they
 *   don't give you, like ordering or sorting.
 */
public final class Q1 {

    public static void main(String[] args) {
        List<String> playlist = new ArrayList<>(List.of("Song A", "Song B", "Song A"));
        Set<String> visitors = new HashSet<>(List.of("alice", "bob", "alice"));
        Map<String, Integer> ages = new HashMap<>(Map.of("alice", 30, "bob", 25));
        Queue<String> printJobs = new ArrayDeque<>(List.of("doc1", "doc2"));

        System.out.println("list keeps duplicates: " + playlist);
        System.out.println("set removes them:      " + visitors.size() + " visitors");
        System.out.println("map lookup:            alice is " + ages.get("alice"));
        System.out.println("queue takes the first: " + printJobs.poll());
    }
}
