# Lambdas: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | From anonymous class to lambda | Very easy | |
| 2 | Writing a functional interface | Easy | Q1 |
| 3 | `Supplier`, `Consumer`, `Function`, `Predicate` | Easy | Q2 |
| 4 | Lambda syntax | Easy | Q1 |
| 5 | Method references | Easy–medium | Q3 |
| 6 | Capturing variables | Medium | Q4 |
| 7 | Composing functions | Medium | Q3 |
| 8 | Primitive and two-argument interfaces | Medium | Q3 |
| 9 | Functions that return functions | Medium | Q7 |
| 10 | Putting it together: strategies as lambdas | Medium | Q2, Q9 |

---

## Q1: From anonymous class to lambda
Sort a `List<String>` of names (`"Charlotte"`, `"Bob"`, `"Alice"`) by length using an **anonymous class** that implements `Comparator<String>`. Then sort a fresh copy again using a lambda instead. Print both results: `[Bob, Alice, Charlotte]`.

What is a lambda, and when can you use one?

## Q2: Writing a functional interface
*Builds on Q1.*
Write:
```java
@FunctionalInterface
interface Calculator {
    int apply(int a, int b);
}

static int compute(Calculator calculator, int a, int b)    // calls calculator.apply(a, b)
```
Create `add`, `subtract` and `multiply` calculators as lambdas, and call `compute` with each one and the numbers 6 and 3 (`9`, `3` and `18`). What does the annotation do? Try adding a second abstract method to see.

## Q3: `Supplier`, `Consumer`, `Function`, `Predicate`
*Builds on Q2.*
Use each of the four core interfaces in `java.util.function` once. Declare each as a variable with the right type, e.g. `Supplier<String> newId = ...`:
- generating a random id (hint: `UUID.randomUUID().toString()`)
- printing a message, e.g. `"hello"`
- converting a `String` to its length: `"lambda"` gives `6`
- checking whether a number is even: `4` gives `true`, `7` gives `false`

Call each one. What's the abstract method called in each?

## Q4: Lambda syntax
*Builds on Q1.*
Write a lambda in each of these forms, assigning each to a suitable `java.util.function` type, and call it:
- no parameters: prints `"no parameters"`
- one parameter without brackets: adds `"!"`, so `"hi"` gives `hi!`
- two parameters: adds two `Integer`s, so 2 and 3 give `5`
- explicit parameter types: repeats a `String` n times, so `"ab"` and 3 give `ababab`
- a block body `{ ... }` with a `return`: takes nothing, stores `"hello"` in a variable, and returns it in upper case (`HELLO`)

When are the brackets, the braces and the `return` optional?

## Q5: Method references
*Builds on Q3.*
Rewrite each lambda as a method reference, assign it to a suitable functional interface, and name the kind of method reference each one is (static, bound instance, unbound instance or constructor):
- `s -> Integer.parseInt(s)`
- `s -> System.out.println(s)`
- `s -> s.toUpperCase()`
- `() -> new ArrayList<String>()`

Try them out: make a list with the fourth, add the third's result for `"hello"` and the first's result for `"42"` (as a `String`), then print every element with the second: `HELLO`, then `42`.

## Q6: Capturing variables
*Builds on Q4.*
Start from `List<String> list = List.of("a", "b", "c")`. Try to count its elements with `list.forEach(x -> count++)`, where `count` is a local `int`. Leave the line commented out with the compiler error. Why doesn't it compile? What does "effectively final" mean?

Show a better way to get the count, and show that a lambda *can* use a local variable that's never reassigned (e.g. `String prefix = "item-"`, to print `item-a`, `item-b` and `item-c`).

## Q7: Composing functions
*Builds on Q3.*
Given `record Product(String name, double price, boolean inStock)` and the products `new Product("  pen ", 1.5, true)`, `new Product(" laptop", 999, true)` and `new Product("mug  ", 8, false)`:
- build `Predicate<Product>` "in stock and cheaper than 20" by combining two smaller predicates with `and`, and its opposite using `negate`
- build a `Function<String, String>` that trims a name, upper-cases it, then adds the prefix `"ITEM: "`, using `andThen`

Print each product's label and the result of both predicates. Then show the difference between `andThen` and `compose` with `x -> x + 1` and `x -> x * 2` applied to 3.

Expected for the products (label, predicate, opposite):
```
ITEM: PEN     true   false
ITEM: LAPTOP  false  true
ITEM: MUG     false  true
```

## Q8: Primitive and two-argument interfaces
*Builds on Q3.*
Write and call one of each:
- `IntPredicate`: is it positive? (`-3` gives `false`); `IntUnaryOperator`: square it (`7` gives `49`); `ToIntFunction<String>`: its length (`"four"` gives `4`)
- `BiFunction<String, Integer, String>`: repeat a string n times (`"ab"` and `3` give `ababab`); `BinaryOperator<Integer>`: the larger of two (`4` and `9` give `9`)

Why do the `Int...` versions exist?

## Q9: Functions that return functions
*Builds on Q7.*
Write:
```java
static IntUnaryOperator multiplier(int factor)                    // multiplier(3).applyAsInt(5) == 15
static <T, R> Function<T, R> memoize(Function<T, R> function)    // caches each result in a Map<T, R>
```
Show that the memoized function only calls the original once per distinct input: wrap a "slow" square function that prints each time it's called, then call the memoized one with 4, 4 and 5.

**Test data:**
```java
multiplier(3).applyAsInt(5)     // 15
multiplier(10).applyAsInt(5)    // 50
Function<Integer, Integer> slowSquare = n -> {
    System.out.println("computing " + n);
    return n * n;
};
Function<Integer, Integer> fastSquare = memoize(slowSquare);
fastSquare.apply(4)             // 16, after printing "computing 4"
fastSquare.apply(4)             // 16, without printing anything
fastSquare.apply(5)             // 25, after printing "computing 5"
```

## Q10: Putting it together: strategies as lambdas
*Builds on Q2 and Q9.*
A shop has pricing rules: no discount, 10% off, buy-3-pay-for-2 (on each item line), and "£5 off orders over £50". Prices are in pence.
```java
record Item(String name, long pricePence, int quantity) { }

@FunctionalInterface
interface PricingRule {
    long total(List<Item> basket, long subtotal);        // returns the price after this rule
    default PricingRule andThen(PricingRule next)        // applies this rule, then next to the result
}

static long subtotal(List<Item> basket)                  // sum of price x quantity
```
- Implement each rule as a lambda rather than a class, and store them in a `LinkedHashMap<String, PricingRule>`.
- Price a basket (3 socks at 800, 1 hat at 2,500 and 1 scarf at 1,500: the subtotal is 6,400) with each rule, printing the rule's name and the total in pounds.
- Then add a combined rule, "3 for 2, then £5 off", made with `andThen`.

Expected totals: no discount `64.00`, 10% off `57.60`, 3 for 2 `56.00`, £5 off over £50 `59.00`, and "3 for 2, then £5 off" `51.00`.
