# equals and hashCode: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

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

Show it with two `String`s created with `new String("hello")`, and with two objects of a simple class of your own that doesn't override `equals`.

## Q2: What `hashCode()` is for
*Builds on Q1.*
What is `hashCode()` used for? State the rules that `equals()` and `hashCode()` must follow together (the "contract").

Can two objects that are *not* equal have the same hash code? Find two different `String`s that share a hash code to show it.

## Q3: Writing `equals` and `hashCode`
*Builds on Q2.*
Write a `Point` class with `int x` and `int y`, and override `equals`, `hashCode` and `toString` correctly. Two points are equal if their `x` and `y` are equal.

Show that two separately created `Point(1, 2)` objects are equal, and that a `HashSet` treats them as the same element.

## Q4: Overriding `equals` without `hashCode`
*Builds on Q3.*
Copy your `Point` but leave out `hashCode`. Add `new Point(1, 2)` to a `HashSet`, then:
- check whether the set `contains(new Point(1, 2))`
- add another `new Point(1, 2)` and print the set's size

Compare the results with Q3's `Point`, and explain why they differ.

## Q5: Changing an object inside a `HashSet`
*Builds on Q3.*
Make a version of `Point` that has a `setX` method, with `equals` and `hashCode` written as in Q3. Add a point to a `HashSet`, then call `setX` on that same point.

Does the set still `contains` it? Can you `remove` it? Explain what happened, and how to avoid it.

## Q6: Records
*Builds on Q3.*
Rewrite `Point` as a `record`. What do you get without writing it yourself? Show it working in a `HashSet`.

Why do records make good `HashMap` keys?

## Q7: `equals` and inheritance
*Builds on Q3 and Q6.*
Take Q3's `Point`, but don't make it `final`. Its `equals` uses `instanceof`. Create `ColorPoint extends Point`, which adds a `String color`, and override `equals` so that colour is compared too.

For a `Point(1, 2)` and a red `ColorPoint(1, 2)`, print `point.equals(colorPoint)` and `colorPoint.equals(point)`. Which rule of the `equals` contract does this break? Show a design that avoids the problem.

## Q8: `Comparable`
Write a `Version` record (`major`, `minor`, `patch`) that implements `Comparable<Version>` so versions sort in the right order. Add `Version.parse("1.10.0")`.

Sort `1.10.0`, `1.2.0`, `1.2.10` and `1.2.9`. Then sort the same values as plain strings: why is that order wrong?

## Q9: `Comparator`
*Builds on Q8.*
Given a `Person` record (`firstName`, `lastName`, `age`), sort a list of people:
1. by last name, then first name
2. by age, oldest first
3. by last name, and then by age with the oldest first within each last name

What's the difference between `Comparable` and `Comparator`, and when would you use each?

## Q10: Putting it together: a book catalogue
*Builds on Q3, Q8 and Q9.*
Write a `Book` class with `isbn`, `title` and `author`. Two `Book` objects are the same book if they have the same ISBN, even if a title was typed slightly differently.
- Implement `equals`/`hashCode` based on the ISBN.
- Implement `Comparable<Book>` so that its order agrees with `equals`.
- Given a list of scanned books containing duplicates, count the copies of each book in a `HashMap<Book, Integer>`.
- Print the unique books sorted by author, then title.

Why is `Book` a normal class here rather than a record?
