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
What is a stream, and how is it different from a collection? What's the difference between an *intermediate* and a *terminal* operation? Give the names of three of each.

## Q2: `filter`, `map`, `sorted`, `toList`
*Builds on Q1.*
From a list of `Person`, get the names of everyone aged 30 or over, upper-cased, in alphabetical order.

## Q3: Numbers: `reduce`, `sum`, `average`
*Builds on Q2.*
- Find the total and the average age of the people, using `mapToInt`.
- Then find the total using `reduce` instead.
- Then use `IntStream.rangeClosed` to sum the numbers from 1 to 100.

Why is `mapToInt` better than `map` here?

## Q4: `Collectors`: `toMap`, `joining`
*Builds on Q2.*
- Build a `Map<String, Integer>` of name to age.
- Then build a map of city to name. What goes wrong when two people live in the same city, and how do you fix it?
- Finally, join all the names into one string: `"[Alice, Bob, ...]"`.

## Q5: Grouping and partitioning
*Builds on Q4.*
Produce:
- people grouped by city: `Map<String, List<Person>>`
- the number of people in each city
- the names (not the whole `Person`) in each city
- the average age per city
- people split into under-30s and 30-and-over, using `partitioningBy`

## Q6: `Optional`
*Builds on Q2.*
- Find the first person from "Paris". If there is none, use a default.
- Find the oldest person and print their name if one exists.

Explain the difference between `orElse` and `orElseGet`. Why should you avoid calling `get()` on an `Optional`?

## Q7: `flatMap`
*Builds on Q2.*
- Given a list of sentences, produce a sorted list of all the distinct words.
- Given a list of `Order(id, List<String> items)`, produce one list of every item ordered.

## Q8: Laziness, reuse and infinite streams
*Builds on Q1.*
- Use `peek` to show the order in which a `filter → map → findFirst` pipeline processes elements.
- Show what happens if you use the same stream twice.
- Generate the first 10 powers of 2 with `Stream.iterate`.

## Q9: Parallel streams
*Builds on Q3.*
Sum the numbers 1 to 10 million with a sequential stream and with a parallel stream. Then show that adding to a shared `ArrayList` from a parallel `forEach` gives the wrong result, and fix it. When are parallel streams worth using?

## Q10: Putting it together: sales report
*Builds on Q4–Q7.*
Given `Sale(region, product, quantity, unitPrice)` records, produce:
1. the total revenue per region, sorted by region
2. the best-selling product (by quantity) in each region
3. the regions whose revenue is above the average region revenue
