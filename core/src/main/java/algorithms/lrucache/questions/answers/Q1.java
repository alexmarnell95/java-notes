package algorithms.lrucache.questions.answers;

/**
 * Q1: What an LRU cache is.
 *
 * A cache with a fixed capacity. When it's full, LEAST RECENTLY USED means evicting the entry that
 * hasn't been read or written for the longest time. The bet is that something used recently will
 * probably be used again soon ("temporal locality").
 *
 *   capacity 3, order shown most recent first:
 *   A      [A]
 *   B      [B A]
 *   C      [C B A]
 *   A      [A C B]     hit: A moves to the front
 *   D      [D A C]     full: evict B, the least recently used
 *   B      [B D A]     miss (B was evicted): evict C
 *
 * O(1) matters because a cache exists to make things FAST. If every lookup or eviction had to scan
 * all the entries (O(n)), a big cache would be slow, which defeats the point.
 *
 * Other policies: LFU (least FREQUENTLY used), FIFO (oldest inserted), TTL (expire after a time), and
 * random. Caffeine uses W-TinyLFU, which mixes recency and frequency.
 *
 * Remember:
 * - LRU = evict whatever was touched longest ago. Both get AND put count as "touching".
 * - Requirement: O(1) get, put and evict. That's why it needs a hash map plus a linked list (Q3).
 */
public final class Q1 {

    public static void main(String[] args) {
        System.out.println("See the comment above: this question is about definitions.");
    }
}
