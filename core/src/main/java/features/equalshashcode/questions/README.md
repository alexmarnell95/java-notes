# equals and hashCode: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.

Put the classes each answer needs inside that question's file as nested `static` classes. A later question can then reuse them, e.g. `Q4` uses `Q3.Point`.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | `==` vs `equals()` | Very easy | |
| 2 | What `hashCode()` is for | Very easy | Q1 |
| 3 | Writing `equals` and `hashCode` | Easy | Q2 |
| 4 | Overriding `equals` without `hashCode` | Easy | Q3 |
| 5 | Changing an object inside a `HashSet` | Easy–medium | Q3 |
| 6 | Records | Easy | Q3 |
| 7 | `equals` and inheritance | Medium | Q3, Q6 |
| 8 | `Comparable` | Easy–medium | |
| 9 | `Comparator` | Medium | Q8 |
| 10 | Putting it together: a book catalogue | Medium | Q3, Q8, Q9 |

---

## Q1: `==` vs `equals()`
What's the difference between `==` and `equals()` when comparing two objects? What does `equals()` do if a class doesn't override it?

In `main`, print `==` and `equals` for:
- two `String`s created with `new String("hello")`
- two `new Dog("Rex")` objects, where `Dog` is a simple class of your own: `static final class Dog` with a `private final String name` and a `toString()`, but **no** `equals`

## Q2: What `hashCode()` is for
*Builds on Q1.*
What is `hashCode()` used for? State the rules that `equals()` and `hashCode()` must follow together (the "contract"), as a comment.

Can two objects that are *not* equal have the same hash code? Show it by printing the hash codes of `"Aa"` and `"BB"`, and whether they're `equals`.

## Q3: Writing `equals` and `hashCode`
*Builds on Q2.*
Write a `Point` class and override the three methods correctly:
```java
static final class Point {
    private final int x;
    private final int y;
    Point(int x, int y)
    @Override public boolean equals(Object o)    // equal if x and y are both equal
    @Override public int hashCode()              // hint: Objects.hash(...)
    @Override public String toString()           // e.g. "Point(1, 2)"
}
```
Show that two separately created `Point(1, 2)` objects are `equals` (but not `==`), and that a `HashSet` treats them as the same element (its size is 1 after adding both).

**Test data:**
```java
Point a = new Point(1, 2);
a                                // Point(1, 2)
a.equals(new Point(1, 2))        // true
a == new Point(1, 2)             // false
a.equals(new Point(2, 1))        // false
a.equals("Point(1, 2)")          // false: a different type
a.equals(null)                   // false: no exception
```

## Q4: Overriding `equals` without `hashCode`
*Builds on Q3.*
Copy your `Point` as `PointWithoutHashCode`, with the same `equals` but no `hashCode`. Add `new PointWithoutHashCode(1, 2)` to a `HashSet`, then:
- print whether the set `contains(new PointWithoutHashCode(1, 2))`
- add another `new PointWithoutHashCode(1, 2)` and print the set's size

Compare the results with Q3's `Point`, and explain why they differ.

## Q5: Changing an object inside a `HashSet`
*Builds on Q3.*
Make a mutable version of `Point`:
```java
static final class MutablePoint {
    private int x;              // not final: it can change
    private final int y;
    MutablePoint(int x, int y)
    void setX(int x)
    // equals, hashCode and toString as in Q3
}
```
Add `new MutablePoint(1, 2)` to a `HashSet`, then call `setX(99)` on that same point. Print whether the set still `contains` it, whether `remove` works, and what printing the set shows. Explain what happened, and how to avoid it.

## Q6: Records
*Builds on Q3.*
Rewrite `Point` as `record Point(int x, int y) { }`. What do you get without writing it yourself? Show that two separate `new Point(1, 2)` records count once in a `HashSet`, and print one to see its `toString`.

Why do records make good `HashMap` keys?

Show it: `put(new Point(0, 0), "origin")` in a `Map<Point, String>`, then look it up with another `new Point(0, 0)`.

## Q7: `equals` and inheritance
*Builds on Q3 and Q6.*
Write a non-final `Point` and a subclass:
```java
static class Point {                       // not final, so it can be extended
    Point(int x, int y)
    // equals uses `o instanceof Point other`; hashCode as in Q3
}
static final class ColorPoint extends Point {
    private final String color;
    ColorPoint(int x, int y, String color)
    // equals also compares colour (and only matches other ColorPoints); hashCode includes colour
}
```
For `new Point(1, 2)` and `new ColorPoint(1, 2, "red")`, print `point.equals(colorPoint)` and `colorPoint.equals(point)`. Which rule of the `equals` contract does this break?

Then show a design that avoids the problem: a `record ColoredPoint(Q6.Point point, String color)` that *contains* a point instead of extending it.

Print `equals` both ways for `new Q6.Point(1, 2)` and `new ColoredPoint(new Q6.Point(1, 2), "red")` too: the two results should now agree.

## Q8: `Comparable`
Write a record that sorts versions in the right order:
```java
record Version(int major, int minor, int patch) implements Comparable<Version> {
    static Version parse(String text)                 // "1.10.0" -> Version(1, 10, 0); the text is always three numbers
    @Override public int compareTo(Version other)     // major first, then minor, then patch
    @Override public String toString()                // back to "1.10.0"
}
```
Sort `1.10.0`, `1.2.0`, `1.2.10` and `1.2.9` as `Version`s. Then sort the same values as plain strings: why is that order wrong?

**Test data:**
```java
Version.parse("1.10.0")                                          // 1.10.0
Version.parse("1.2.9").compareTo(Version.parse("1.2.10")) < 0    // true
```

Expected order as `Version`s: `[1.2.0, 1.2.9, 1.2.10, 1.10.0]`.

## Q9: `Comparator`
*Builds on Q8.*
Given `record Person(String firstName, String lastName, int age)`, write a helper that returns a sorted copy, leaving the original list unchanged:
```java
static List<Person> sorted(List<Person> people, Comparator<Person> order)
```
Build three `Comparator<Person>`s (with `Comparator.comparing`, `thenComparing` and friends, not by hand) and print the list sorted:
1. by last name, then first name
2. by age, oldest first
3. by last name, and then by age with the oldest first within each last name

What's the difference between `Comparable` and `Comparator`, and when would you use each?

**Test data:**
```java
List<Person> people = List.of(
        new Person("Alice", "Smith", 30),
        new Person("Bob", "Jones", 45),
        new Person("Carol", "Smith", 52),
        new Person("Alice", "Jones", 28));
```

Expected order:
1. Alice Jones, Bob Jones, Alice Smith, Carol Smith
2. Carol Smith (52), Bob Jones (45), Alice Smith (30), Alice Jones (28)
3. Bob Jones (45), Alice Jones (28), Carol Smith (52), Alice Smith (30)

## Q10: Putting it together: a book catalogue
*Builds on Q3, Q8 and Q9.*
Two `Book` objects are the same book if they have the same ISBN, even if a title was typed slightly differently.
```java
static final class Book implements Comparable<Book> {
    private final String isbn;
    private final String title;
    private final String author;
    Book(String isbn, String title, String author)    // none may be null
    String isbn(), String title(), String author()      // getters
    @Override public boolean equals(Object o)          // ISBN only
    @Override public int hashCode()                    // ISBN only
    @Override public int compareTo(Book other)         // must agree with equals: returns 0 exactly when the ISBNs match
    @Override public String toString()                 // e.g. "Orwell - 1984 [978-0451524935]"
}
```
- Given a `List<Book>` of scanned books containing duplicates (including one with a slightly different title), count the copies of each book in a `Map<Book, Integer>`.
- Print the unique books sorted by author, then title, using a `Comparator`.

Why is `Book` a normal class here rather than a record?

**Test data:**
```java
List<Book> scanned = List.of(
        new Book("978-0134685991", "Effective Java", "Joshua Bloch"),
        new Book("978-0321349606", "Java Concurrency in Practice", "Brian Goetz"),
        new Book("978-0134685991", "Effective Java 3rd Ed.", "Joshua Bloch"),    // same ISBN, different title
        new Book("978-0596009205", "Head First Java", "Kathy Sierra"),
        new Book("978-0321349606", "Java Concurrency in Practice", "Brian Goetz"));
scanned.get(0).equals(scanned.get(2))       // true
scanned.get(0).compareTo(scanned.get(2))    // 0
```

Expected (copies, then book):
```
2 x Brian Goetz - Java Concurrency in Practice [978-0321349606]
2 x Joshua Bloch - Effective Java [978-0134685991]
1 x Kathy Sierra - Head First Java [978-0596009205]
```
