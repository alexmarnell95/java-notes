# Trie: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What a trie is | Very easy | [trees](../../tree/notes/README.md) |
| 2 | Insert and contains | Easy | Q1 |
| 3 | Prefix search and autocomplete | Medium | Q2 |
| 4 | Any characters, prefix counts and delete | Medium | Q3 |
| 5 | Autocomplete ranked by popularity | Medium | Q4 |

---

## Q1: What a trie is
What's a trie (prefix tree)? Draw one (as a comment) containing `car`, `cart`, `cat` and `dog`. What do `insert`, `contains` and `startsWith` cost? Why would you use one instead of a `HashSet<String>`?

## Q2: Insert and contains
*Builds on Q1.*
Write a trie for lowercase `a`–`z` words:
```java
static final class Trie {
    static final class Node {
        final Node[] children = new Node[26];    // children['c' - 'a'] is the child for 'c'
        boolean isWord;                          // true if a word ends here
    }
    private final Node root = new Node();
    void insert(String word)
    Node find(String prefix)          // the node at the end of the prefix, or null if the path doesn't exist
    boolean contains(String word)     // uses find
}
```
Insert `car`, `cart`, `cat` and `dog`, then check `contains` for `cart`, `ca` (a prefix, not a word) and `cow`. Then make a trie with only `cart` in it, and check `contains("car")`. Why do you need the `isWord` flag?

## Q3: Prefix search and autocomplete
*Builds on Q2.*
Write these on top of Q2's `Trie`:
```java
static boolean startsWith(Q2.Trie trie, String prefix)
static List<String> wordsWithPrefix(Q2.Trie trie, String prefix)    // every stored word starting with prefix, in alphabetical order
private static void collect(Q2.Trie.Node node, StringBuilder path, List<String> results)    // depth-first, children in a-z order
```
Insert `tea, ten, to, tension, ted, inn, in`, then show `startsWith` for `"te"` and `"x"`, and `wordsWithPrefix` for `"te"` (`[tea, ted, ten, tension]`), `"in"` (`[in, inn]`) and `"z"` (none).

## Q4: Any characters, prefix counts and delete
*Builds on Q3.*
Write a new trie whose children are a `Map`, so any characters work:
```java
static final class Trie {
    static final class Node {
        final Map<Character, Node> children = new HashMap<>();
        int passCount;                  // how many words pass through (or end at) this node
        boolean isWord;
    }
    void insert(String word)            // ignore a word that's already there, so the counts stay right
    boolean contains(String word)
    Node find(String prefix)
    int countWithPrefix(String prefix)  // O(length of prefix), using passCount
    boolean delete(String word)         // false if it wasn't there; also removes nodes no longer needed (passCount 0)
}
```
Insert `"café"`, `"car"`, `"cart"`, `"C++"` and `"cat"` (non-letters now work), print prefix counts (`countWithPrefix("ca")` is 4), delete one word, and show the counts and `contains` afterwards.

## Q5: Autocomplete ranked by popularity
*Builds on Q4.*
Make the `Q5` class itself the trie, storing a search count for each word:
```java
static final class Node {
    final Map<Character, Node> children = new TreeMap<>();
    int searches;                                   // 0 means "not a word"
}
record Suggestion(String word, int searches) { }    // prints as e.g. "java (4)"
private final Node root = new Node();
void recordSearch(String word)                      // adds the word if new, and increments its count
List<Suggestion> suggest(String prefix, int k)      // the k most-searched words with that prefix;
                                                    // ties in alphabetical order
```
Record each search in `"java javascript java jvm java javadoc javascript jvm jakarta java kotlin"`. Then `suggest("ja", 3)` gives `java (4), javascript (2), jakarta (1)`, `suggest("jv", 3)` gives `jvm (2)` and `suggest("x", 3)` gives an empty list.
