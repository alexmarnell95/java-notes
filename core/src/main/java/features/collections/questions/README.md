# Collections: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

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
In a sentence each, describe `List`, `Set`, `Map` and `Queue`, and give a real situation where you'd choose each one. Which of them extend `Collection`?

## Q2: `ArrayList` vs `LinkedList`
*Builds on Q1.*
Give the Big-O cost of `get(i)`, `add(e)` at the end, and `add(0, e)` at the front, for both `ArrayList` and `LinkedList`. Which should you use by default, and why?

## Q3: The three `Set`s
*Builds on Q1.*
Add `"banana"`, `"apple"`, `"cherry"` and `"apple"` to a `HashSet`, a `LinkedHashSet` and a `TreeSet`. Print each one. What order does each keep, and what does each cost?

## Q4: Counting with a `HashMap`
*Builds on Q1.*
Count how often each word appears in `"the cat and the hat and the bat"`. Do it twice: once with `getOrDefault`, and once with `merge`. Then print each word and its count by looping over `entrySet()`.

## Q5: The three `Map`s
*Builds on Q3 and Q4.*
- Repeat Q4's counting with a `LinkedHashMap` and a `TreeMap`, and compare the output order.
- Then use a `TreeMap<Integer, String>` of exam grade boundaries (`0 → "F"`, `50 → "C"`, `70 → "B"`, `85 → "A"`) to find the grade for a score, using `floorEntry`.

## Q6: Removing while iterating
Remove all even numbers from a `List<Integer>` using a for-each loop. What happens? Fix it in two different ways.

## Q7: `ArrayDeque` as a stack and a queue
Use one `ArrayDeque` as a stack (last in, first out), and another as a queue (first in, first out). Use the right methods for each. Why is `ArrayDeque` recommended over the old `Stack` class?

## Q8: `PriorityQueue`: top K
*Builds on Q7.*
Use a `PriorityQueue` to find the 3 largest numbers in a list **without sorting the whole list**. Then use a `PriorityQueue` with a `Comparator` to process tasks in priority order.

## Q9: Immutable and unmodifiable collections
Compare `List.of(...)`, `Collections.unmodifiableList(list)`, `List.copyOf(list)` and `Arrays.asList(...)`.
- Which allow `add`?
- Which allow `set`?
- Which allow `null`?
- Which change when the original list changes?

Show each case.

## Q10: Putting it together: order report
*Builds on Q4, Q5 and Q8.*
Given a list of book orders (`customer`, `title`), produce:
1. each customer's set of titles, with customers in alphabetical order and each customer's titles sorted (use `computeIfAbsent`)
2. the total orders per title
3. the 2 best-selling titles
