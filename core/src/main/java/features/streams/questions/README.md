# Streams: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Most questions use this record: `record Person(String name, int age, String city) {}`

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What a stream is | Very easy | |
| 2 | `filter`, `map`, `sorted`, `toList` | Easy | Q1 |
| 3 | Numbers: `reduce`, `sum`, `average` | Easy | Q2 |
| 4 | `Collectors`: `toMap`, `joining` | Easy–medium | Q2 |
| 5 | Grouping and partitioning | Medium | Q4 |
| 6 | `Optional` | Easy–medium | Q2 |
| 7 | `flatMap` | Medium | Q2 |
| 8 | Laziness, reuse and infinite streams | Medium | Q1 |
| 9 | Parallel streams | Medium | Q3 |
| 10 | Putting it together: sales report | Medium | Q4–Q7 |

---

## Q1: What a stream is
What is a stream, and how is it different from a collection? What's the difference between an *intermediate* and a *terminal* operation? Answer in comments, and give the names of three of each.

In `main`, start from `List.of(5, 2, 8, 1, 9)` and, in one pipeline, keep the numbers greater than 2, multiply each by 10, sort them and collect them to a list (`[50, 80, 90]`). Label each step in a comment as source, intermediate or terminal, and print the original list to show it hasn't changed.

Questions 2–6 all use this data. Put it in your `Q2`, and reuse it from the later questions as `Q2.PEOPLE`:
```java
record Person(String name, int age, String city) { }

static final List<Person> PEOPLE = List.of(
        new Person("Carol", 35, "London"),
        new Person("Alice", 30, "Paris"),
        new Person("Bob", 25, "London"),
        new Person("Dave", 41, "Berlin"),
        new Person("Eve", 28, "Paris"));
```

## Q2: `filter`, `map`, `sorted`, `toList`
*Builds on Q1.*
In a single stream pipeline, get a `List<String>` of the names of everyone aged 30 or over, upper-cased, in alphabetical order. Expected: `[ALICE, CAROL, DAVE]`.

## Q3: Numbers: `reduce`, `sum`, `average`
*Builds on Q2.*
- Find the total age (`int`) and the average age (`double`) of `PEOPLE`, using `mapToInt`.
- Then find the total using `reduce` instead.
- Then use `IntStream.rangeClosed` to sum the numbers from 1 to 100.

Why is `mapToInt` better than `map` here?

Expected: total `159`, average `31.8`, and `5050` for 1 to 100.

## Q4: `Collectors`: `toMap`, `joining`
*Builds on Q2.*
- Build a `Map<String, Integer>` of name to age.
- Then build a `Map<String, String>` of city to name. What goes wrong when two people live in the same city (catch and print the exception)? Fix it by passing a merge function to `toMap` that joins the names, e.g. `London=Carol & Bob`, and a `TreeMap::new` so the cities come out sorted.
- Finally, join all the names into one `String`: `"[Carol, Alice, Bob, Dave, Eve]"`.

Expected for the maps: `{Bob=25, Eve=28, Alice=30, Carol=35, Dave=41}` (in any order), then `{Berlin=Dave, London=Carol & Bob, Paris=Alice & Eve}`.

## Q5: Grouping and partitioning
*Builds on Q4.*
Using `Collectors.groupingBy` and `partitioningBy`, produce and print:
- people grouped by city: `Map<String, List<Person>>`
- the number of people in each city: `Map<String, Long>`
- the names (not the whole `Person`) in each city: `Map<String, List<String>>`
- the average age per city: `Map<String, Double>`
- people split into under-30s and 30-and-over: `Map<Boolean, List<Person>>`

Expected (the cities may be in another order, unless you ask for a `TreeMap`):
```
counts:   {Berlin=1, London=2, Paris=2}
names:    {Berlin=[Dave], London=[Carol, Bob], Paris=[Alice, Eve]}
averages: {Berlin=41.0, London=30.0, Paris=29.0}
30+:      false = Bob and Eve, true = Carol, Alice and Dave
```

## Q6: `Optional`
*Builds on Q2.*
- Find the name of the first person from `"Paris"`, or `"nobody"` if there is none (expected: `Alice`).
- Find the oldest person and print their name if one exists (use `max` and `ifPresent`; expected: `Dave`).

Then explain the difference between `orElse` and `orElseGet` by writing:
```java
static String expensiveDefault()    // prints "computing default..." and returns "nobody"
```
Call `Optional.of("Alice").orElse(expensiveDefault())` and `.orElseGet(Q6::expensiveDefault)`, and see which one prints. Then look for someone from `"Madrid"` with `orElseGet`: now the default is needed, so it runs. Why should you avoid calling `get()` on an `Optional`?

## Q7: `flatMap`
*Builds on Q2.*
- Given `List.of("the quick brown fox", "the lazy dog", "quick quick")`, produce a sorted `List<String>` of all the distinct words: `[brown, dog, fox, lazy, quick, the]`.
- Given `record Order(int id, List<String> items)` and two orders, `(1, [pen, ink])` and `(2, [paper])`, produce one `List<String>` of every item ordered: `[pen, ink, paper]`.

## Q8: Laziness, reuse and infinite streams
*Builds on Q1.*
- Use `peek` to print each element as it passes through a `filter → map → findFirst` pipeline over `List.of("apple", "banana", "cherry", "date")`, looking for the first word longer than 5 letters, upper-cased (`BANANA`). Which elements are never looked at?
- Store a stream in a variable and call two terminal operations on it. What happens? (Catch and print the exception.)
- Generate the first 10 powers of 2 with `Stream.iterate` and `limit`: `[1, 2, 4, ..., 512]`.

## Q9: Parallel streams
*Builds on Q3.*
- Sum the numbers 1 to 10 million (as a `long`: e.g. `IntStream.rangeClosed(1, 10_000_000).asLongStream().sum()`) with a sequential stream and with a parallel stream, timing each.
- Show that adding the numbers 0 to 99,999 to a shared `ArrayList` from a parallel `forEach` gives the wrong size (or an exception). Then fix it with `collect`/`toList()` instead.

When are parallel streams worth using?

The sum is `50000005000000`, and the correct list size is `100000`.

## Q10: Putting it together: sales report
*Builds on Q4–Q7.*
Given:
```java
record Sale(String region, String product, int quantity, double unitPrice) {
    double revenue()    // quantity x unitPrice
}

List<Sale> sales = List.of(
        new Sale("North", "Widget", 10, 2.5), new Sale("North", "Gadget", 3, 10.0),
        new Sale("North", "Widget", 5, 2.5), new Sale("South", "Gadget", 8, 10.0),
        new Sale("South", "Widget", 2, 2.5), new Sale("East", "Doohickey", 20, 1.0));
```
produce and print, with streams:
1. `Map<String, Double>`: the total revenue per region, sorted by region (hint: `groupingBy` with a `TreeMap::new` argument)
2. the best-selling product (by total quantity) in each region, e.g. `best in North: Widget`
3. `List<String>`: the regions whose revenue is above the average region revenue

Expected:
```
{East=20.0, North=67.5, South=85.0}
best in East: Doohickey, North: Widget, South: Gadget
[North, South]        (the average is 57.50)
```
