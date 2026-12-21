# Keywords: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

This topic is mostly about **when and why** to use a keyword, not just what it does. Start with the examples; the questions practise the judgement calls around `static` and `final`, the two you'll make most often.

## Keyword map

| Keyword | Use it when | Example or question |
|---|---|---|
| `static` (field, method) | It belongs to the class, not to one object: constants, helpers that only use their parameters, factory methods | [`StaticExample`](../examples/StaticExample.java), Q1–Q3 |
| `static` (nested class) | The nested class doesn't need an instance of the outer class: almost always | [`StaticNestedClassExample`](../examples/StaticNestedClassExample.java), Q4 |
| `final` | Fields that never change (make this your default), methods or classes that must not be overridden or extended | [`FinalExample`](../examples/FinalExample.java), Q5 |
| `transient` | A field must not be serialised: secrets, caches, things that can't be serialised | [`TransientExample`](../examples/TransientExample.java) |
| `default`, `static`, `private` in interfaces | Adding behaviour to an interface without breaking its implementations, and helpers for it | [`InterfaceKeywordsExample`](../examples/InterfaceKeywordsExample.java), [OOP](../../oop/questions/README.md) Q8 |
| `native` | Almost never by hand: the method is written in C/C++ and loaded through JNI | [`NativeExample`](../examples/NativeExample.java) |
| `assert`, `strictfp`, `goto`, `const`, `var`, `record`, `yield`, `_` | Less common, or not quite keywords | [`LesserKnownKeywordsExample`](../examples/LesserKnownKeywordsExample.java) |
| `public`, `protected`, `private` | Default to `private`, open up only when needed | [OOP `AccessModifiersExample`](../../oop/examples/AccessModifiersExample.java) |
| `abstract`, `extends`, `implements`, `super`, `this` | Inheritance and interfaces | [OOP](../../oop/questions/README.md) Q4–Q8 |
| `synchronized`, `volatile` | Sharing data between threads | [Threading](../../threading/questions/README.md) Q5, Q6 |
| `sealed`, `non-sealed`, `permits`, `record` | Closed type hierarchies, data carriers | [Modern Java](../../modernjava/questions/README.md) Q2, Q6 |
| `throw`, `throws`, `try`, `catch`, `finally` | Errors | [Exceptions](../../exceptions/questions/README.md) |
| effectively final | Variables captured by lambdas | [Lambdas](../../lambdas/questions/README.md) Q6 |

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Static or instance? | Easy | |
| 2 | Static methods aren't polymorphic | Easy–medium | Q1, [OOP](../../oop/questions/README.md) Q6 |
| 3 | The trouble with static mutable state | Easy–medium | Q1 |
| 4 | Static nested or inner class? | Easy–medium | |
| 5 | `final` is not immutable | Easy–medium | [OOP](../../oop/questions/README.md) Q3 |

---

## Q1: Static or instance?
Here's a class where nothing is `static` yet:
```java
class Temperature {
    double absoluteZeroCelsius = -273.15;
    int instancesCreated;
    double celsius;

    Temperature(double celsius) { this.celsius = celsius; }
    double toFahrenheit() { return celsius * 9 / 5 + 32; }
    double celsiusToFahrenheit(double c) { return c * 9 / 5 + 32; }
    Temperature fromFahrenheit(double f) { return new Temperature((f - 32) * 5 / 9); }
    boolean isBelowFreezing() { return celsius < 0; }
}
```
Decide which fields and methods should be `static` (and which should also be `final`), and explain each choice. Then show that `instancesCreated` can't work as an instance field.

## Q2: Static methods aren't polymorphic
*Builds on Q1 and [OOP](../../oop/questions/README.md) Q6.*
Give `Animal` and `Dog extends Animal` both a `static String kind()` and an instance `String name()`. Call both through an `Animal` variable that holds a `Dog`. What does each print, and why? Can you add `@Override` to the static one?

## Q3: The trouble with static mutable state
*Builds on Q1.*
An order class gives each order an id from a static counter:
```java
static final class StaticOrder {
    private static int nextId = 1;
    final int id;
    StaticOrder()                 // id = nextId++
}
```
Show two problems:
- two "tests" that each expect their first order to get id 1 (create an order, then a couple more, and print the ids each "test" sees)
- 4 threads each creating 100,000 orders at once: collect the ids in a `ConcurrentHashMap.newKeySet()` and print how many are distinct

Then fix both with a counter object that's passed in, rather than static:
```java
static final class IdGenerator {
    long nextId()                 // thread-safe: use an AtomicLong
}
static final class Order {
    final long id;
    Order(IdGenerator ids)
}
```

## Q4: Static nested or inner class?
A playlist has two nested classes: a song, and an iterator over its songs. Which should be `static`, and why?
```java
static final class Playlist implements Iterable<Playlist.Song> {
    private final String name;
    private final byte[] coverArt = new byte[50_000_000];    // makes a leak easy to see
    private final List<Song> songs = new ArrayList<>();
    Playlist(String name)
    void add(Song song)
    // nested: Song (a title and a length in seconds), and SongIterator implements Iterator<Song>
}
```
Then show the hidden reference an inner class can keep to its outer object. Add an inner (non-static) `InnerSong` whose `toString()` uses the playlist's `name`. Keep one song, drop the playlist (`playlist = null`), and check with a `WeakReference<Playlist>` and `System.gc()` whether the playlist was collected. Do this once for a static `Song` and once for an `InnerSong`.

## Q5: `final` is not immutable
*Builds on [OOP](../../oop/questions/README.md) Q3.*
This class has `final` everywhere, yet a caller can still change it:
```java
final class Basket {
    private final String owner;
    private final List<String> items;
    private final int[] quantities;
    Basket(String owner, List<String> items, int[] quantities) { ... }
    List<String> items() { return items; }
    int[] quantities() { return quantities; }
}
```
Show what each `final` does and doesn't stop, then make `Basket` truly immutable.
