# Modern Java: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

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
Rewrite some local variable declarations using `var`. Where can `var` be used, and where can't it? Give an example where `var` makes the code *harder* to read.

## Q2: Records
Write a `Temperature` record holding degrees Celsius:
- reject values below absolute zero (−273.15) in a compact constructor
- add a `fahrenheit()` method and a static factory `ofFahrenheit(double)`
- make it implement `Comparable<Temperature>`

What can't a record do that a normal class can?

## Q3: Text blocks
Write a JSON document and an SQL query as text blocks. Fill a value into the JSON with `formatted()`. How does Java decide how much indentation to remove? How do you avoid the trailing newline?

## Q4: Switch expressions
Write a method that returns the number of days in a month (as an `enum Month`, ignoring leap years) using a switch **expression**:
- use arrow labels and several labels on one case
- use a block that `yield`s a value

Why doesn't it need a `default` case?

## Q5: Pattern matching for `instanceof`
Rewrite this method using pattern matching. Then add a condition to one pattern with `&&`.
```java
static String describe(Object o) {
    if (o instanceof String) { String s = (String) o; return "String of length " + s.length(); }
    if (o instanceof Integer) { Integer i = (Integer) o; return "Integer " + i; }
    return "something else";
}
```

## Q6: Sealed classes and interfaces
*Builds on Q2.*
Write a `sealed interface Shape` that permits only `Circle`, `Square` and `Rectangle`, each a record. What does `sealed` give you that a normal interface doesn't? What do `final`, `sealed` and `non-sealed` mean on a permitted subclass?

## Q7: Pattern matching in `switch`
*Builds on Q4–Q6.*
Write `area(Shape)` as a `switch` over Q6's sealed `Shape`, with a pattern for each type and no `default`. Then:
- add a guarded case (`when`) for squares with side 0
- show what the compiler does if you add a new shape and forget to handle it

## Q8: Record patterns
*Builds on Q2 and Q7.*
With `record Point(int x, int y)` and `record Line(Point start, Point end)`:
- write `length(Object o)` that takes a `Line` apart in one pattern: `Line(Point(var x1, var y1), Point(var x2, var y2))`
- write a `switch` that names points on the axes ("origin", "on the x-axis", ...) using nested record patterns and guards

## Q9: Unnamed variables `_`
*Builds on Q8.*
Use `_` for:
- a pattern component you don't need
- an unused caught exception
- an unused lambda parameter

Why is `_` better than inventing a name like `ignored`?

## Q10: Putting it together: an expression evaluator
*Builds on Q6–Q8.*
Model arithmetic expressions as a sealed interface `Expr` with records `Num(double)`, `Add(Expr, Expr)`, `Mul(Expr, Expr)` and `Neg(Expr)`. Write:
- `eval(Expr)`
- `show(Expr)`, which prints e.g. `(2 + 3) * -4`
- `simplify(Expr)`, which turns `x * 1` into `x`, `x + 0` into `x`, and `-(-x)` into `x`

Use switch pattern matching throughout.
