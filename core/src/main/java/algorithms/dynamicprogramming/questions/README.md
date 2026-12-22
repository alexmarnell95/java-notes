# Dynamic programming: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What dynamic programming is: memoised Fibonacci | Easy | [recursion Q3](../../recursion/questions/README.md) |
| 2 | Bottom-up tabulation: climbing stairs | Easy | Q1 |
| 3 | Coin change, and why greedy fails | Medium | Q2 |
| 4 | Grid paths with obstacles | Medium | Q2 |
| 5 | Longest common subsequence | Medium | Q4 |
| 6 | 0/1 knapsack | Medium | Q4 |
| 7 | Edit distance | Medium | Q5 |

---

## Q1: What dynamic programming is: memoised Fibonacci
What are *overlapping subproblems* and *optimal substructure*? Answer in comments. Then add a memo (cache) to the naive recursive Fibonacci from recursion Q3:
```java
private static long calls;                            // incremented on every call
static long fibMemo(int n, Map<Integer, Long> memo)   // looks in memo first; stores each result before returning
```
Print `fibMemo(30, new HashMap<>())` and the number of calls (59, against about 2.7 million for the naive version). What's the difference between memoisation (top-down) and tabulation (bottom-up)?

## Q2: Bottom-up tabulation: climbing stairs
*Builds on Q1.*
You can climb 1 or 2 steps at a time. In how many ways can you climb `n` stairs? Write the recurrence (as a comment), then:
```java
static long waysTable(int n)            // fills a long[n + 1] table bottom-up
static long waysConstantSpace(int n)    // the same answers, keeping only the last two values
```
Print both for n = 1 to 10, and for n = 50.

**Test data:**
```java
waysTable(1)             // 1
waysTable(2)             // 2
waysTable(3)             // 3
waysTable(4)             // 5
waysTable(10)            // 89
waysConstantSpace(10)    // 89
waysConstantSpace(50)    // 20365011074
```

## Q3: Coin change, and why greedy fails
*Builds on Q2.*
Write:
```java
static List<Integer> greedy(int[] coinsDescending, int amount)    // always take the biggest coin that fits
static List<Integer> fewestCoins(int[] coins, int amount)         // DP: the fewest coins, as a list of the coins used;
                                                                  // null if the amount can't be made
```
For coins `{1, 3, 4}` and amount 6, greedy gives `[4, 1, 1]`, but the best is `[3, 3]`. Hint: alongside the table of fewest coins for each amount, record the last coin used, so you can rebuild the list.

**Test data:**
```java
greedy(new int[] {4, 3, 1}, 6)            // [4, 1, 1]
fewestCoins(new int[] {1, 3, 4}, 6)       // [3, 3]
fewestCoins(new int[] {5, 10}, 3)         // null: impossible
int[] uk = {1, 2, 5, 10, 20, 50, 100, 200};
fewestCoins(uk, 289).size()               // 7: 200 + 50 + 20 + 10 + 5 + 2 + 2, in any order
```

## Q4: Grid paths with obstacles
*Builds on Q2.*
Write:
```java
static long countPaths(boolean[][] blocked)
// the number of paths from the top-left to the bottom-right, moving only right or down; blocked[r][c] = true is a wall
```
If the start or the end is blocked, the answer is 0.

**Test data:**
```java
countPaths(new boolean[3][3])      // 6: an open 3x3 grid
boolean[][] grid = new boolean[3][3];
grid[1][1] = true;                 // block the centre
countPaths(grid)                   // 2
countPaths(new boolean[10][10])    // 48620
grid[0][0] = true;                 // block the start
countPaths(grid)                   // 0
```

## Q5: Longest common subsequence
*Builds on Q4.*
Write:
```java
static String lcs(String a, String b)    // a longest common subsequence (print its length too)
```
For `"ABCBDAB"` and `"BDCABA"` the length is 4 (e.g. `"BCBA"`: several answers are possible). Fill the table of LCS lengths, then walk back from the bottom-right corner to rebuild the subsequence. How is a subsequence different from a substring? Where is LCS used?

**Test data:**
```java
lcs("ABCBDAB", "BDCABA").length()        // 4
lcs("the cat sat", "the hat sat on")     // the at sat
lcs("abc", "xyz").length()               // 0
```

## Q6: 0/1 knapsack
*Builds on Q4.*
Given `record Item(String name, int weight, int value)` and these items:
```java
List.of(new Item("laptop", 3, 2000), new Item("camera", 1, 1500),
        new Item("guitar", 4, 3000), new Item("books", 2, 400))
```
and a bag that holds weight 5, maximise the total value, taking each item at most once. Fill a table `best[i][w]` (the best value using the first `i` items with capacity `w`), then walk back through it to print the chosen items. (You can write this in `main`, or in a method.)

Expected: a total value of 4500, with the camera and the guitar.

## Q7: Edit distance
*Builds on Q5.*
Write:
```java
static int editDistance(String a, String b)    // the fewest single-character inserts, deletes and replacements
```
`"kitten"` → `"sitting"` is 3, and `"flaw"` → `"lawn"` is 2. Then use it to suggest the closest word from a small dictionary (`synchronized`, `volatile`, `transient`, `interface`, `instanceof`) for the typos `"volitile"`, `"synchronised"` and `"instanseof"`.

**Test data:**
```java
editDistance("kitten", "sitting")    // 3
editDistance("flaw", "lawn")         // 2
editDistance("", "abc")              // 3
editDistance("same", "same")         // 0
```

The suggestions should be `volatile`, `synchronized` and `instanceof`.
