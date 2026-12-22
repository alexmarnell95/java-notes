# Modern Java: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.

These are the language features added between Java 10 and Java 25. The version that made each one final is shown in brackets.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | `var` (10) | Very easy | |
| 2 | Records (16) | Easy | |
| 3 | Text blocks (15) | Easy | |
| 4 | Switch expressions (14) | Easy | |
| 5 | Pattern matching for `instanceof` (16) | Easy | |
| 6 | Sealed classes and interfaces (17) | Easy–medium | Q2 |
| 7 | Pattern matching in `switch` (21) | Medium | Q4–Q6 |
| 8 | Record patterns (21) | Medium | Q2, Q7 |
| 9 | Unnamed variables `_` (22) | Easy–medium | Q8 |
| 10 | Putting it together: an expression evaluator | Medium | Q6–Q8 |

---

## Q1: `var`
Write a few local variable declarations using `var`: an `ArrayList<String>`, a `HashMap<String, List<Integer>>`, and the loop variable of a for-each over that map's `entrySet()`. Add `"alice"` to the list, put `"alice"` → `[1, 2]` in the map, and print each entry.

Where can `var` be used, and where can't it? Show (in comments) three places it doesn't compile. Then give an example where `var` makes the code *harder* to read: a helper such as
```java
static List<Integer> process()    // returns List.of(1, 2, 3)
```
called as `var result = process();`, where you can't see the type without looking it up.

## Q2: Records
Write a record holding degrees Celsius:
```java
record Temperature(double celsius) implements Comparable<Temperature> {
    static final double ABSOLUTE_ZERO = -273.15;
    // compact constructor: throws IllegalArgumentException below absolute zero
    static Temperature ofFahrenheit(double fahrenheit)
    double fahrenheit()
    @Override public int compareTo(Temperature other)
}
```
In `main`, create `new Temperature(37)` and `Temperature.ofFahrenheit(212)`, print them, compare them, and show `new Temperature(-300)` being rejected.

What can't a record do that a normal class can?

**Test data:**
```java
new Temperature(37)                                                   // Temperature[celsius=37.0]
new Temperature(37).fahrenheit()                                      // 98.6
Temperature.ofFahrenheit(212)                                         // Temperature[celsius=100.0]
Temperature.ofFahrenheit(212).compareTo(new Temperature(37)) > 0      // true
new Temperature(-300);                                                // throws IllegalArgumentException
```

## Q3: Text blocks
Write these two as text blocks, and print both. In the JSON, use `%s` and `%d` placeholders for the name and the age, and fill in `"Alice"` and `30` with `formatted()`. The JSON shouldn't end with a newline; the SQL should.

How does Java decide how much indentation to remove? How do you avoid the trailing newline?

```
{
  "name": "Alice",
  "age": 30
}
```
```
SELECT id, name
FROM users
WHERE active = true
```

## Q4: Switch expressions
Write:
```java
enum Month { JAN, FEB, MAR, APR, MAY, JUN, JUL, AUG, SEP, OCT, NOV, DEC }
static int daysIn(Month month)    // ignoring leap years
```
using a switch **expression**:
- use arrow labels, with several labels on one case (`case APR, JUN, SEP, NOV -> 30;`)
- for `FEB`, use a block that prints a note and then `yield`s 28

Why doesn't it need a `default` case?

**Test data:**
```java
daysIn(Month.JAN)    // 31
daysIn(Month.FEB)    // 28, after printing a note such as "ignoring leap years"
daysIn(Month.SEP)    // 30
```

## Q5: Pattern matching for `instanceof`
Rewrite this method using pattern matching:
```java
static String describe(Object o) {
    if (o instanceof String) { String s = (String) o; return "String of length " + s.length(); }
    if (o instanceof Integer) { Integer i = (Integer) o; return "Integer " + i; }
    return "something else";
}
```
Then add a condition to one pattern with `&&`: return `"a blank String"` for a string that `isBlank()`. Call it with `"hello"`, `"   "`, `42` and `3.14`.

**Test data:**
```java
describe("hello")    // String of length 5
describe("   ")      // a blank String
describe(42)         // Integer 42
describe(3.14)       // something else
```

## Q6: Sealed classes and interfaces
*Builds on Q2.*
Write:
```java
sealed interface Shape permits Circle, Square, Rectangle { }
record Circle(double radius) implements Shape { }
record Square(double side) implements Shape { }
record Rectangle(double width, double height) implements Shape { }
```
In `main`, put `new Circle(1)`, `new Square(2)` and `new Rectangle(2, 3)` in a `Shape[]` and print each one. (Q7 works out their areas.)

What does `sealed` give you that a normal interface doesn't? Show (in a comment) what happens if another class tries to implement `Shape`. What do `final`, `sealed` and `non-sealed` mean on a permitted subclass?

## Q7: Pattern matching in `switch`
*Builds on Q4–Q6.*
Write:
```java
static double area(Q6.Shape shape)
```
as a `switch` over Q6's sealed `Shape`, with a pattern for each type and no `default`. Then:
- add a guarded case (`when`) for squares with side 0, which prints "degenerate square" and yields 0
- show (in a comment) what the compiler says if you add a new shape and forget to handle it

**Test data:**
```java
area(new Q6.Square(3))         // 9.0
area(new Q6.Square(0))         // 0.0, after printing "degenerate square"
area(new Q6.Rectangle(2, 5))   // 10.0
String.format("%.2f", area(new Q6.Circle(1)))    // 3.14
```

## Q8: Record patterns
*Builds on Q2 and Q7.*
With `record Point(int x, int y)` and `record Line(Point start, Point end)`, write:
```java
static double length(Object o)    // throws IllegalArgumentException if o isn't a Line
static String where(Point p)      // "origin", "on the x-axis at 3", "on the y-axis at -2" or "at (1, 2)"
```
- `length` should take a `Line` apart in one pattern: `Line(Point(var x1, var y1), Point(var x2, var y2))`.
- `where` should be a `switch` using record patterns and `when` guards.

**Test data:**
```java
length(new Line(new Point(0, 0), new Point(3, 4)))    // 5.0
length("not a line")       // throws IllegalArgumentException
where(new Point(0, 0))     // origin
where(new Point(3, 0))     // on the x-axis at 3
where(new Point(0, -2))    // on the y-axis at -2
where(new Point(1, 2))     // at (1, 2)
```

## Q9: Unnamed variables `_`
*Builds on Q8.*
Use `_` for each of these:
```java
static int xOf(Object o)           // x of a Q8.Point, or -1: use _ for the y you don't need
static int parseOrZero(String s)   // 0 if it isn't a number: use _ for the caught exception
```
and, in `main`, for an unused lambda parameter (e.g. a `BiFunction<String, Integer, String>` that ignores its second argument) and an unused for-each loop variable (counting the elements of `List.of("a", "b", "c")`).

Why is `_` better than inventing a name like `ignored`?

**Test data:**
```java
xOf(new Q8.Point(7, 99))    // 7
xOf("not a point")          // -1
parseOrZero("12")           // 12
parseOrZero("oops")         // 0
```

## Q10: Putting it together: an expression evaluator
*Builds on Q6–Q8.*
Model arithmetic expressions as:
```java
sealed interface Expr permits Num, Add, Mul, Neg { }
record Num(double value) implements Expr { }
record Add(Expr left, Expr right) implements Expr { }
record Mul(Expr left, Expr right) implements Expr { }
record Neg(Expr operand) implements Expr { }

static double eval(Expr e)
static String show(Expr e)        // e.g. "(2 + 3) * -4": brackets only where needed; whole numbers without ".0"
static Expr simplify(Expr e)      // x * 1 -> x, x + 0 -> x, -(-x) -> x, applied all the way down
```
Use switch pattern matching throughout. Test with `new Mul(new Add(new Num(2), new Num(3)), new Neg(new Num(4)))` (shows `(2 + 3) * -4 = -20.0`), and simplify `new Add(new Mul(new Neg(new Neg(new Num(7))), new Num(1)), new Num(0))` to `7`.

**Test data:**
```java
Expr e = new Mul(new Add(new Num(2), new Num(3)), new Neg(new Num(4)));
show(e)                  // (2 + 3) * -4
eval(e)                  // -20.0
Expr messy = new Add(new Mul(new Neg(new Neg(new Num(7))), new Num(1)), new Num(0));
show(simplify(messy))    // 7
```
