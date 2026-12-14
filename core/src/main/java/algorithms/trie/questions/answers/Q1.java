package algorithms.trie.questions.answers;

/**
 * Q1: What a trie is.
 *
 * A tree where each EDGE is a character, and each path from the root spells a prefix. Words that share
 * a prefix share the nodes for it. A flag marks the nodes where a complete word ends (marked *).
 *
 *          (root)
 *          /    \
 *         c      d
 *         |      |
 *         a      o
 *        / \     |
 *       r*  t*   g*
 *       |
 *       t*
 *
 * insert / contains / startsWith: O(L), where L is the length of the word or prefix. It doesn't depend
 * on how many words are stored.
 *
 * Versus HashSet<String>: contains is also about O(L) (hashing the string), but a HashSet can't answer
 * "which words start with 'ca'?" without checking every word. A trie answers prefix questions directly.
 * Uses: autocomplete, spell checkers, IP routing (longest prefix match), and word games.
 *
 * Remember:
 * - Trie = a prefix tree. Every operation costs the word's length, not the number of words.
 * - Its strength is PREFIX queries. Its cost is memory (a node per character, and child arrays or maps).
 */
public final class Q1 {

    public static void main(String[] args) {
        System.out.println("See the comment above: this question is about definitions.");
    }
}
