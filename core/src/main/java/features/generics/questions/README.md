# Generics: practice questions

12 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Why generics exist | Very easy | |
| 2 | Generic classes | Easy | Q1 |
| 3 | Generic methods | Easy | Q2 |
| 4 | Bounded type parameters | Easy–medium | Q3 |
| 5 | `? extends` wildcards | Medium | Q4 |
| 6 | `? super` wildcards and PECS | Medium | Q5 |
| 7 | Extending generic classes | Easy–medium | Q2, Q4 |
| 8 | Choosing a wildcard | Medium | Q5, Q6 |
| 9 | `Comparable<? super T>` and `Comparator<? super T>` | Medium | Q4, Q6 |
| 10 | Type erasure | Medium | Q2 |
| 11 | Generic interfaces | Medium | Q2, Q7 |
| 12 | Putting it together | Medium | Q4–Q6, Q9 |

---

## Q1: Why generics exist
What problem do generics solve? Write two static methods in your `Q1` class:
- `static void withoutGenerics()`: put the `String` `"hello"` and the `Integer` `5` into a raw `List` (one with no type parameter, e.g. `List list = new ArrayList();`), then read both back with a cast to `String`. Run it and note **when** and **where** it fails.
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
- In `main`, create a `Box<String>` holding `"Alice"`, a `Box<Integer>` holding `3` (add 1 to its value using `get` and `set`, with no casts) and a `Pair<String, Integer>` of `"age"` and `30`. Print them: `Alice`, `4` and `Pair[first=age, second=30]`. Show (in a comment) what happens if you call `set(5)` on the `Box<String>`.

## Q3: Generic methods
*Builds on Q2.*
Write these as `static` generic methods in `Q3`:
```java
static <T> T firstOrDefault(List<T> list, T defaultValue)    // the first element, or defaultValue if the list is empty
static <T> void swap(T[] array, int i, int j)                // swaps two elements in place
static <A, B> Q2.Pair<A, B> pairOf(A a, B b)                 // uses your Pair from Q2
```
Call each one without specifying the types explicitly, e.g. `firstOrDefault(names, "none")` and `firstOrDefault(List.<Integer>of(), -1)`. How does Java know what `T` is?

**Test data:**
```java
List<String> names = List.of("Alice", "Bob");
firstOrDefault(names, "none")                    // Alice
firstOrDefault(List.<Integer>of(), -1)           // -1
String[] letters = {"a", "b", "c"};
swap(letters, 0, 2);
letters                                          // [c, b, a]
pairOf("pi", 3.14)                               // Pair[first=pi, second=3.14]
```

(Print an array with `Arrays.toString`.)

## Q4: Bounded type parameters
*Builds on Q3.*
Write a generic method that returns the largest element of a list:
```java
static <T> T max(List<T> list)      // throws IllegalArgumentException if the list is empty
```
Loop through the list comparing elements with `compareTo` (don't use `Collections.max`). Why doesn't it compile with a plain `<T>`? Fix it by adding a bound to `T`, then show it working with a `List<Integer>` and a `List<String>`.

**Test data:**
```java
max(List.of(3, 9, 4))                      // 9
max(List.of("pear", "apple", "zebra"))     // zebra
max(List.<Integer>of())                    // throws IllegalArgumentException
```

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

**Test data:**
```java
List<Integer> ints = List.of(1, 2, 3);
List<Double> doubles = List.of(1.5, 2.5);
List<Number> mixed = List.of(1, 2.5);
sum(ints)              // 6.0
sum(doubles)           // 4.0
sumInvariant(mixed)    // 3.5
```

## Q6: `? super` wildcards and PECS
*Builds on Q5.*
Write:
```java
static void addNumbers(List<? super Integer> list)                          // adds 1, 2 and 3
static <T> void copy(List<? super T> destination, List<? extends T> source)   // adds every element of source to destination
```
- Call `addNumbers` with a `List<Integer>`, a `List<Number>` and a `List<Object>`. Inside it, what type do you get back if you read an element with `list.get(0)`?
- Use `copy` to copy the `List<Integer>` `[10, 20]` into a `List<Number>` that already holds `0.5`.

Explain the rule "PECS", and which parameter of `copy` is the producer and which is the consumer.

Start `addNumbers` with three empty `ArrayList`s: each ends up as `[1, 2, 3]`. The result of `copy` is `[0.5, 10, 20]`.

## Q7: Extending generic classes
*Builds on Q2 and Q4.*
Write a generic base class and three subclasses, as nested types inside `Q7`. Each subclass does something different with `T`: it keeps it, fixes it, or narrows it.
```java
static class Shelf<T> {
    void add(T item)
    T get(int index)
    int size()
}

static final class LabelledShelf<T> extends Shelf<T> {                // keeps T
    LabelledShelf(String label)
    String label()
}

static final class BookShelf extends Shelf<String> {                  // fixes T to String
    @Override void add(String title)    // throws IllegalArgumentException("blank title") if the title is blank, otherwise adds it
    int totalLength()                   // the lengths of all the titles added together; 0 if empty
}

static final class NumberShelf<N extends Number> extends Shelf<N> {   // narrows T to Numbers
    double total()                      // adds them all up using doubleValue(); 0.0 if empty
}
```
- `Shelf` keeps its items in a `private final List<T>`. No casts anywhere.
- In `main`:
  - Add `"apple"` and `"pear"` to a `LabelledShelf<String>` labelled `"Fruit"`, and print `Fruit: 2 items`.
  - Add `"Dune"` and `"Emma"` to a `BookShelf` and print its `totalLength()` (`8`). Then catch the exception from `add(" ")` and print `rejected: blank title`.
  - Print the `total()` of a `NumberShelf<Integer>` holding 1, 2 and 3 (`6.0`), and of a `NumberShelf<Double>` holding 1.5 and 2.5 (`4.0`).
- Which of these compile? Put each one in `main`. Comment out the ones that don't, and copy in the compiler error:
  ```java
  Shelf<Integer> a = ints;                       // ints is your NumberShelf<Integer>
  Shelf<Number> b = ints;
  Shelf<? extends Number> c = ints;
  Shelf<String> d = books;                       // books is your BookShelf
  NumberShelf<String> e = new NumberShelf<>();
  ```
- What would change if `BookShelf` extended the raw type `Shelf` (no `<String>`)? Would `@Override` on `add(String)` still compile? Would `totalLength()` need a cast?

## Q8: Choosing a wildcard
*Builds on Q5 and Q6.*
Each method below compiles, but it's too strict: it rejects calls it should accept. Copy them into `Q8`. Then change each parameter to the most flexible type that still compiles: `?`, `? extends`, `? super`, or leave it as it is.
```java
static int countNulls(List<Object> list)              // how many elements are null
static double average(List<Number> numbers)           // uses doubleValue(); 0.0 if the list is empty
static void addZeros(List<Integer> list, int count)   // adds count zeros to the end
static <T> void moveAll(List<T> from, List<T> to)     // adds every element of from to the end of to, then clears from
static <T> void rotate(List<T> list)                  // moves the first element to the end; does nothing if the size is under 2
```
In `main`, these calls must compile and give these results:
```java
List<String> names = Arrays.asList("a", null, "b", null);   // List.of doesn't allow nulls
List<Integer> ints = List.of(1, 2, 3, 4);
List<Double> doubles = List.of(1.5, 2.5);
List<Integer> empty = List.of();
List<Number> numbers = new ArrayList<>();
List<Object> objects = new ArrayList<>(List.of("x"));
List<Integer> from = new ArrayList<>(List.of(1, 2));
List<Number> to = new ArrayList<>(List.of(0.5));
List<String> letters = new ArrayList<>(List.of("a", "b", "c"));

countNulls(names)       // 2
average(ints)           // 2.5
average(doubles)        // 2.0
average(empty)          // 0.0
addZeros(numbers, 2)    // numbers is [0, 0]
addZeros(objects, 1)    // objects is [x, 0]
moveAll(from, to)       // to is [0.5, 1, 2], from is []
rotate(letters)         // letters is [b, c, a]
```
Use typed variables like these, not inline `List.of(...)` calls. Java would infer an inline `List.of(1, 2)` as whatever type the parameter needs, and hide the problem.

For each method, say in a comment which wildcard you chose and why. Also explain:
- `moveAll` calls `from.clear()`. Does that still compile once `from` has a wildcard? Why?
- Why can't `rotate` take a `List<?>`? (Try it and copy in the compiler error.)

## Q9: `Comparable<? super T>` and `Comparator<? super T>`
*Builds on Q4 and Q6.*
Write, as nested types inside `Q9`:
```java
static class Employee implements Comparable<Employee> {
    Employee(String name, int salary)
    String name()
    int salary()
    public int compareTo(Employee other)    // by salary, lowest first
    public String toString()                // e.g. "Bob (70000)"
}

static final class Manager extends Employee {   // no compareTo of its own: it inherits Employee's
    Manager(String name, int salary)
}
```
And these static methods. Each one throws `IllegalArgumentException` if the list is empty:
```java
static <T extends Comparable<T>> T maxStrict(List<T> list)            // your max from Q4, renamed
static <T extends Comparable<? super T>> T max(List<T> list)          // the same body, with a wider bound
static <T> T maxBy(List<T> list, Comparator<? super T> comparator)    // the largest element according to comparator
```
Use this test data:
```java
List<Employee> employees = List.of(new Employee("Alice", 50_000), new Employee("Bob", 70_000));
List<Manager> managers = List.of(new Manager("Carol", 120_000), new Manager("Dave", 90_000));
Comparator<Employee> byName = Comparator.comparing(Employee::name);
```
- `maxStrict(employees)` returns `Bob (70000)`. Show (in a comment) that `maxStrict(managers)` doesn't compile. Which `Comparable` does `Manager` implement, and which one does the bound ask for?
- `max(managers)` returns `Carol (120000)`. Assign the result to a `Manager` variable, with no cast.
- `maxBy(managers, byName)` returns `Dave (90000)`. Show (in a comment) that it wouldn't compile if the parameter were a plain `Comparator<T>`.
- Copy `managers` into an `ArrayList` and sort it with `Collections.sort`. Printing it gives `[Dave (90000), Carol (120000)]`. Look up the signature of `Collections.sort`: why does it accept a `List<Manager>`?

## Q10: Type erasure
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
In `main`, use a `Container<StringBuilder>` to create a `StringBuilder` and a `StringBuilder[]` of length 3, and print the array's length. Then show erasure directly: is a `new ArrayList<String>()` the same class at runtime as a `new ArrayList<Integer>()`? And does `instanceof List<?>` compile?

## Q11: Generic interfaces
*Builds on Q2 and Q7.*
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
- In `main`, create a `Repository<User, String>` with `new InMemoryRepository<>(User::username)`. Then:

**Test data:**
```java
Repository<User, String> users = new InMemoryRepository<>(User::username);
users.save(new User("alice", "alice@example.com"));
users.save(new User("bob", "bob@example.com"));
users.findById("alice")    // Optional[User[username=alice, email=alice@example.com]]
users.findById("carol")    // Optional.empty
users.save(new User("alice", "new@example.com"));    // same id, so it replaces the first one
users.findAll()            // [User[username=alice, email=new@example.com], User[username=bob, email=bob@example.com]]
```

## Q12: Putting it together
*Builds on Q4–Q6 and Q9.*
Write a method that returns the key whose value is largest, or `null` if the map is empty. Start from this signature, then make it as flexible as possible:
```java
static <K, V> K keyWithMaxValue(Map<K, V> map)
```
It should work for:
- a `Map<String, Integer>`
- a `Map<String, Manager>`, where `Manager extends Employee`, and `Employee implements Comparable<Employee>` (comparing by an `int salary`). `Manager` has no `compareTo` of its own: it inherits `Employee`'s.

Explain each part of your final signature. Hint: the finished bound on `V` looks like the one on `Collections.max`.

**Test data:**
```java
Map<String, Integer> stock = Map.of("apples", 3, "pears", 7, "plums", 5);
keyWithMaxValue(stock)                             // pears
keyWithMaxValue(new HashMap<String, Integer>())    // null
Map<String, Manager> managers = Map.of("Alice", new Manager(90_000), "Bob", new Manager(120_000));
keyWithMaxValue(managers)                          // Bob
```
