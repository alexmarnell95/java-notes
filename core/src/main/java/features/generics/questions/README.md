# Generics: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Why generics exist | Very easy | |
| 2 | Generic classes | Easy | Q1 |
| 3 | Generic methods | Easy | Q2 |
| 4 | Bounded type parameters | Easy–medium | Q3 |
| 5 | `? extends` wildcards | Medium | Q4 |
| 6 | `? super` wildcards and PECS | Medium | Q5 |
| 7 | Type erasure | Medium | Q2 |
| 8 | Generic interfaces | Medium | Q2 |
| 9 | Putting it together | Medium | Q4–Q6 |

---

## Q1: Why generics exist
What problem do generics solve? Show it by putting a `String` and an `Integer` into a raw `List` (one with no type parameter), then reading them back as `String`s. Then show how `List<String>` stops the mistake at compile time.

## Q2: Generic classes
*Builds on Q1.*
Write:
- a generic class `Box<T>` that holds one value, with `get()` and `set(T)`
- a generic record `Pair<A, B>` with two values of possibly different types

Create a `Box<String>`, a `Box<Integer>` and a `Pair<String, Integer>`.

## Q3: Generic methods
*Builds on Q2.*
Write these as `static` generic methods:
- `firstOrDefault(List<T> list, T defaultValue)`
- `swap(T[] array, int i, int j)`
- `pairOf(A a, B b)`, which returns a `Pair<A, B>`

Call them without specifying the types explicitly. How does Java know what `T` is?

## Q4: Bounded type parameters
*Builds on Q3.*
Write a generic `max(List<T> list)` that returns the largest element. Why doesn't it compile with a plain `<T>`? Fix it with a bound, and show it working with `Integer`s and `String`s.

## Q5: `? extends` wildcards
*Builds on Q4.*
Write `sum(List<? extends Number> numbers)` and call it with a `List<Integer>` and a `List<Double>`.
- Why can't a method that takes `List<Number>` accept a `List<Integer>`?
- Why can't you `add` to a `List<? extends Number>`?

## Q6: `? super` wildcards and PECS
*Builds on Q5.*
- Write `addNumbers(List<? super Integer> list)`, which adds 1, 2 and 3. Call it with a `List<Integer>`, a `List<Number>` and a `List<Object>`.
- Then write `copy(List<? super T> destination, List<? extends T> source)`.

Explain the rule "PECS".

## Q7: Type erasure
*Builds on Q2.*
What is type erasure? Show three things it stops you doing inside a generic class `Container<T>`:
- creating a `new T()`
- creating a `new T[10]`
- checking `instanceof List<String>`

Then show the usual workaround of passing a `Class<T>`.

## Q8: Generic interfaces
*Builds on Q2.*
Write a generic interface `Repository<T, ID>` with `save(T)`, `findById(ID)` (returning `Optional<T>`) and `findAll()`. Implement it as `InMemoryRepository<T, ID>`. It takes a `Function<T, ID>` that extracts each entity's id. Use it for a `User` record, with a `String` id.

## Q9: Putting it together
*Builds on Q4–Q6.*
Write `keyWithMaxValue(Map<K, V> map)`, which returns the key whose value is largest. Make it as flexible as possible: it should work for a `Map<String, Integer>` and also for a map whose values only inherit `Comparable` from a parent class. Explain each part of your method's signature.
