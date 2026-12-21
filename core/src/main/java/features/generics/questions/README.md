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
What problem do generics solve? Write two static methods in your `Q1` class:
- `static void withoutGenerics()`: put a `String` and an `Integer` into a raw `List` (one with no type parameter, e.g. `List list = new ArrayList();`), then read both back with a cast to `String`. Run it and note **when** and **where** it fails.
- `static void withGenerics()`: do the same with a `List<String>`, and show (in a comment) the line that no longer compiles.

## Q2: Generic classes
*Builds on Q1.*
Write, as nested types inside `Q2`:
```java
static final class Box<T> {
    Box(T value)       // the starting value
    T get()
    void set(T value)
}
record Pair<A, B>(A first, B second) { }
```
- `Box` keeps its value in a `private T value` field.
- In `main`, create a `Box<String>`, a `Box<Integer>` (add 1 to its value using `get` and `set`, with no casts) and a `Pair<String, Integer>`, and print them. Show (in a comment) what happens if you call `set(5)` on the `Box<String>`.

## Q3: Generic methods
*Builds on Q2.*
Write these as `static` generic methods in `Q3`:
```java
static <T> T firstOrDefault(List<T> list, T defaultValue)    // the first element, or defaultValue if the list is empty
static <T> void swap(T[] array, int i, int j)                // swaps two elements in place
static <A, B> Q2.Pair<A, B> pairOf(A a, B b)                 // uses your Pair from Q2
```
Call each one without specifying the types explicitly, e.g. `firstOrDefault(names, "none")` and `firstOrDefault(List.<Integer>of(), -1)`. How does Java know what `T` is?

## Q4: Bounded type parameters
*Builds on Q3.*
Write a generic method that returns the largest element of a list:
```java
static <T> T max(List<T> list)      // throws IllegalArgumentException if the list is empty
```
Loop through the list comparing elements with `compareTo` (don't use `Collections.max`). Why doesn't it compile with a plain `<T>`? Fix it by adding a bound to `T`, then show it working with a `List<Integer>` and a `List<String>`.

## Q5: `? extends` wildcards
*Builds on Q4.*
Write:
```java
static double sum(List<? extends Number> numbers)     // adds them all up using Number.doubleValue()
static double sumInvariant(List<Number> numbers)      // the same body, but without the wildcard
```
- Call `sum` with a `List<Integer>` and a `List<Double>`.
- Show (in a comment) that `sumInvariant` won't accept the `List<Integer>`. Why not, when an `Integer` is a `Number`?
- Show (in a comment) that `numbers.add(1)` doesn't compile inside `sum`. Why not?

## Q6: `? super` wildcards and PECS
*Builds on Q5.*
Write:
```java
static void addNumbers(List<? super Integer> list)                          // adds 1, 2 and 3
static <T> void copy(List<? super T> destination, List<? extends T> source)   // adds every element of source to destination
```
- Call `addNumbers` with a `List<Integer>`, a `List<Number>` and a `List<Object>`. Inside it, what type do you get back if you read an element with `list.get(0)`?
- Use `copy` to copy a `List<Integer>` into a `List<Number>` that already holds `0.5`.

Explain the rule "PECS", and which parameter of `copy` is the producer and which is the consumer.

## Q7: Type erasure
*Builds on Q2.*
What is type erasure? Inside a generic class `Container<T>`, show (as commented-out lines, with the compiler error) three things it stops you doing:
- creating a `new T()`
- creating a `new T[10]`
- checking `instanceof List<String>`

Then show the usual workaround: pass a `Class<T>` to the constructor and use it.
```java
static final class Container<T> {
    Container(Class<T> type)
    T create() throws ReflectiveOperationException    // a new T, using its no-argument constructor
    T[] createArray(int size)                         // hint: java.lang.reflect.Array.newInstance
}
```
In `main`, use a `Container<StringBuilder>` to create a `StringBuilder` and a `StringBuilder[]`. Then show erasure directly: is a `new ArrayList<String>()` the same class at runtime as a `new ArrayList<Integer>()`? And does `instanceof List<?>` compile?

## Q8: Generic interfaces
*Builds on Q2.*
Write a generic interface and an in-memory implementation of it:
```java
interface Repository<T, ID> {
    void save(T entity);              // adds it, or replaces the existing entity with the same id
    Optional<T> findById(ID id);      // Optional.empty() if there's no entity with that id
    List<T> findAll();                // every entity, in the order they were first saved
}

static final class InMemoryRepository<T, ID> implements Repository<T, ID> {
    InMemoryRepository(Function<T, ID> idExtractor)    // tells the repository how to get an entity's id
}

record User(String username, String email) { }       // the username is the id
```
- Store the entities in a `Map<ID, T>`. Which `Map` keeps them in the order they were added?
- `findAll()` should return a new list, so callers can't change the repository through it.
- In `main`, create a `Repository<User, String>` with `new InMemoryRepository<>(User::username)`. Save two users, then print `findById` for one that exists and one that doesn't, and the size of `findAll()`.

## Q9: Putting it together
*Builds on Q4–Q6.*
Write a method that returns the key whose value is largest, or `null` if the map is empty. Start from this signature, then make it as flexible as possible:
```java
static <K, V> K keyWithMaxValue(Map<K, V> map)
```
It should work for:
- a `Map<String, Integer>`
- a `Map<String, Manager>`, where `Manager extends Employee`, and `Employee implements Comparable<Employee>` (comparing by an `int salary`). `Manager` has no `compareTo` of its own: it inherits `Employee`'s.

Explain each part of your final signature. Hint: the finished bound on `V` looks like the one on `Collections.max`.
