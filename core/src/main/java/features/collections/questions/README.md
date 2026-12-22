# Collections: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | List, Set, Map and Queue | Very easy | |
| 2 | `ArrayList` vs `LinkedList` | Easy | Q1 |
| 3 | The three `Set`s | Easy | Q1 |
| 4 | Counting with a `HashMap` | Easy | Q1 |
| 5 | The three `Map`s | Easy–medium | Q3, Q4 |
| 6 | Removing while iterating | Easy–medium | |
| 7 | `ArrayDeque` as a stack and a queue | Medium | |
| 8 | `PriorityQueue`: top K | Medium | Q7 |
| 9 | Immutable and unmodifiable collections | Medium | |
| 10 | Putting it together: order report | Medium | Q4, Q5, Q8 |

---

## Q1: List, Set, Map and Queue
In a sentence each (as comments), describe `List`, `Set`, `Map` and `Queue`, and give a real situation where you'd choose each one. Which of them extend `Collection`?

In `main`, create one of each from this data, and print them:

- a `List<String>` playlist: `"Song A"`, `"Song B"`, `"Song A"` (keeps the duplicate)
- a `Set<String>` of visitors: `"alice"`, `"bob"`, `"alice"` (hint: `new HashSet<>(List.of(...))`; its size is 2)
- a `Map<String, Integer>` of ages: `"alice"` → 30, `"bob"` → 25 (look up `"alice"`)
- a `Queue<String>` of print jobs: `"doc1"`, `"doc2"` (take the first one: `"doc1"`)

## Q2: `ArrayList` vs `LinkedList`
*Builds on Q1.*
Give the Big-O cost of `get(i)`, `add(e)` at the end, and `add(0, e)` at the front, for both `ArrayList` and `LinkedList` (as a comment). Which should you use by default, and why?

Then show the biggest difference by timing it:
```java
static long timeGets(List<Integer> list)    // loops i = 0..size-1 calling list.get(i); returns the time taken in ms
```
Call it with an `ArrayList` and a `LinkedList`, each holding the numbers 0 to 49,999, and print both times. The exact times depend on your machine, but one should be hundreds of times slower.

## Q3: The three `Set`s
*Builds on Q1.*
Add `"banana"`, `"apple"`, `"cherry"` and `"apple"` to a `HashSet`, a `LinkedHashSet` and a `TreeSet`. Print each one. What order does each keep, and what does each cost (as a comment)?

## Q4: Counting with a `HashMap`
*Builds on Q1.*
Count how often each word appears in `"the cat and the hat and the bat"` (split it on spaces), building a `Map<String, Integer>`. Do it twice:
1. with `getOrDefault`
2. with `merge`

Then print each word and its count by looping over `entrySet()`, one per line, e.g. `the = 3`.

Expected counts, in any order: `the = 3`, `and = 2`, `cat = 1`, `hat = 1`, `bat = 1`. Check that both ways give equal maps (`equals`).

## Q5: The three `Map`s
*Builds on Q3 and Q4.*
- Write a helper that counts the words into whatever map it's given, so you can compare map types:
  ```java
  static Map<String, Integer> count(Map<String, Integer> target, String text)    // returns target
  ```
  `text` is a sentence with its words separated by single spaces. Call it with a new `HashMap`, `LinkedHashMap` and `TreeMap`, using the same text as Q4, and compare the output order.
- Then put exam grade boundaries in a `TreeMap<Integer, String>` (`0 → "F"`, `50 → "C"`, `70 → "B"`, `85 → "A"`) and use `floorEntry` to print the grade for the scores 42, 50, 77 and 99.

**Test data:**
```java
String text = "the cat and the hat and the bat";
count(new HashMap<>(), text)          // e.g. {the=3, bat=1, and=2, cat=1, hat=1}: right counts, but no guaranteed order
count(new LinkedHashMap<>(), text)    // {the=3, cat=1, and=2, hat=1, bat=1}
count(new TreeMap<>(), text)          // {and=2, bat=1, cat=1, hat=1, the=3}
```

The grades for 42, 50, 77 and 99 are `F`, `C`, `B` and `A`.

## Q6: Removing while iterating
Start with `new ArrayList<>(List.of(1, 2, 3, 4, 5, 6))`. Try to remove all even numbers using a for-each loop and `list.remove(...)`. What happens? (Catch the exception and print it.)

Fix it in two different ways, starting from a fresh list each time:
1. with an explicit `Iterator` and `iterator.remove()`
2. with `removeIf`

Both fixed versions should leave `[1, 3, 5]`.

## Q7: `ArrayDeque` as a stack and a queue
Use one `ArrayDeque<String>` as a stack (last in, first out), and another as a queue (first in, first out). Add `"a"`, `"b"` and `"c"` to each, then take them all out again and print the order they come out in. Use the right methods for each (`push`/`pop`/`peek` for the stack; `offer`/`poll`/`peek` for the queue).

Why is `ArrayDeque` recommended over the old `Stack` class?

Expected: the stack gives `c, b, a` and the queue gives `a, b, c`. Also print what `poll()` returns once the queue is empty.

## Q8: `PriorityQueue`: top K
*Builds on Q7.*
Write:
```java
static List<Integer> topK(List<Integer> numbers, int k)    // the k largest, biggest first
```
Use a `PriorityQueue` **without sorting the whole list**: keep at most `k` numbers in it as you go. If the list has fewer than `k` numbers, return them all.

Then add `record Task(String name, int priority)` (1 = most urgent), offer `("write docs", 3)`, `("fix outage", 1)` and `("code review", 2)` to a `PriorityQueue<Task>` built with a `Comparator`, and `poll` them in priority order.

**Test data:**
```java
topK(List.of(5, 1, 9, 3, 7, 2, 8), 3)    // [9, 8, 7]
topK(List.of(4, 6), 3)                   // [6, 4]
```

The tasks come out as `fix outage`, `code review`, `write docs`.

## Q9: Immutable and unmodifiable collections
Compare `List.of(...)`, `Collections.unmodifiableList(list)`, `List.copyOf(list)` and `Arrays.asList(...)`.
- Which allow `add`?
- Which allow `set`?
- Which allow `null`?
- Which change when the original list changes?

Write a helper so each check is one line:
```java
static void tryAdd(String label, List<String> list)    // tries list.add("x"); prints whether it worked or threw UnsupportedOperationException
```
Start from `List<String> original = new ArrayList<>(List.of("a", "b"))` and show each case with this data:

```java
List<String> copy = List.copyOf(original);
List<String> view = Collections.unmodifiableList(original);
String[] array = {"a", "b"};
List<String> asList = Arrays.asList(array);
```
1. Call `tryAdd` with `List.of("a")`, `copy`, `view` and `asList`.
2. Call `asList.set(0, "z")`, then print `array[0]`.
3. Call `original.add("c")`, then print `copy` and `view`.
4. Try `List.of("a", null)`, and catch the exception.

## Q10: Putting it together: order report
*Builds on Q4, Q5 and Q8.*
Given `record Order(String customer, String title)` and a list of orders such as:
```java
List.of(new Order("carol", "Dune"), new Order("alice", "Neuromancer"), new Order("alice", "Dune"),
        new Order("bob", "Dune"), new Order("bob", "Foundation"), new Order("alice", "Foundation"),
        new Order("carol", "Dune"))
```
produce and print:
1. `Map<String, Set<String>>`: each customer's titles, with customers in alphabetical order and each customer's titles sorted, with no duplicates (use `computeIfAbsent`)
2. `Map<String, Integer>`: the total orders per title (use `merge`)
3. `List<String>`: the 2 best-selling titles, best first (use a `PriorityQueue`, as in Q8)

Expected:
```
{alice=[Dune, Foundation, Neuromancer], bob=[Dune, Foundation], carol=[Dune]}
{Neuromancer=1, Dune=4, Foundation=2}        (in any order)
[Dune, Foundation]
```
