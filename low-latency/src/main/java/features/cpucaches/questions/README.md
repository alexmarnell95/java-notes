# CPU caches: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

These questions time small loops with `System.nanoTime` (best of several runs) and JMH. Your numbers will differ from the comments, depending on your CPU's cache sizes. The *shape* of the results is what to look for.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | The memory hierarchy and cache lines | Very easy | |
| 2 | Row-by-row vs column-by-column | Easy | Q1 |
| 3 | Working-set size: finding L1, L2, L3 and RAM | Medium | Q1 |
| 4 | Sequential vs random access, and prefetching | Medium | Q1, Q3 |
| 5 | Object layout: headers, references and boxing | Easy–medium | Q1 |
| 6 | Putting it together: arrays of objects vs arrays of fields | Medium | Q4, Q5 |

---

## Q1: The memory hierarchy and cache lines
What are L1, L2 and L3 caches, and roughly how long does a read from each take, compared with main memory? What is a cache line? Show that summing every 16th `int` of a large array takes about as long as summing every one.

## Q2: Row-by-row vs column-by-column
*Builds on Q1.*
Sum a 4,000 × 4,000 `int[][]` row by row, then column by column. Why is one so much slower? How is a Java 2D array laid out in memory?

## Q3: Working-set size: finding L1, L2, L3 and RAM
*Builds on Q1.*
Measure the time per read for a random pointer chase through arrays of 16 KB up to 256 MB. Explain the steps in the results.

## Q4: Sequential vs random access, and prefetching
*Builds on Q1 and Q3.*
Sum a large array in order, then in a random order. Then sum a `LinkedList<Integer>` and an `ArrayList<Integer>`. What is the hardware prefetcher, and why does it help one and not the other?

## Q5: Object layout: headers, references and boxing
*Builds on Q1.*
Use JOL (Java Object Layout) to show the size of an `Integer`, a small object, and an `Integer[]` vs an `int[]`. What are the object header and compressed references? Why does the JVM reorder fields?

## Q6: Putting it together: arrays of objects vs arrays of fields
*Builds on Q4 and Q5.*
Store a million orders as an `Order[]` of objects, and as separate `long[] price` and `int[] quantity` arrays ("struct of arrays"). Benchmark summing the quantities in each. When is the second layout worth the awkwardness?
