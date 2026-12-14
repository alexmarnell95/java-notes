# Lambdas: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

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
Sort a list of names by length using an **anonymous class** that implements `Comparator<String>`. Then rewrite it as a lambda. What is a lambda, and when can you use one?

## Q2: Writing a functional interface
*Builds on Q1.*
Write a functional interface `Calculator` with one method, `int apply(int a, int b)`, and annotate it with `@FunctionalInterface`. Create `add`, `subtract` and `multiply` calculators as lambdas, and write a method `compute(Calculator c, int a, int b)` that uses them. What does the annotation do?

## Q3: `Supplier`, `Consumer`, `Function`, `Predicate`
*Builds on Q2.*
Use each of the four core interfaces in `java.util.function` once. Use the right one for each job:
- generating a random id
- printing a message
- converting a `String` to its length
- checking whether a number is even

What's the abstract method called in each one?

## Q4: Lambda syntax
*Builds on Q1.*
Write a lambda in each of these forms:
- no parameters
- one parameter without brackets
- two parameters
- explicit parameter types
- a block body `{ ... }` with a `return`

When are the brackets, the braces and the `return` optional?

## Q5: Method references
*Builds on Q3.*
Rewrite each lambda as a method reference, and name the kind of method reference each one is:
- `s -> Integer.parseInt(s)`
- `s -> System.out.println(s)`
- `s -> s.toUpperCase()`
- `() -> new ArrayList<String>()`

## Q6: Capturing variables
*Builds on Q4.*
Try to count list elements with `list.forEach(x -> count++)`, where `count` is a local variable. Why doesn't it compile? What does "effectively final" mean? Show a better way to get the count.

## Q7: Composing functions
*Builds on Q3.*
Given a list of `Product(name, price, inStock)` records:
- build a `Predicate` "in stock and cheaper than 20" using `and`, and its opposite using `negate`
- build a `Function` that trims a name, upper-cases it, then adds a prefix, using `andThen`

What's the difference between `andThen` and `compose`?

## Q8: Primitive and two-argument interfaces
*Builds on Q3.*
Use:
- `IntPredicate`, `IntUnaryOperator` and `ToIntFunction<String>`
- `BiFunction<String, Integer, String>` and `BinaryOperator<Integer>`

Why do the `Int...` versions exist?

## Q9: Functions that return functions
*Builds on Q7.*
Write:
- `multiplier(int factor)`, which returns an `IntUnaryOperator`
- `memoize(Function<T, R> f)`, which returns a function that caches the results of `f`

Show that the memoized function only calls `f` once per distinct input.

## Q10: Putting it together: strategies as lambdas
*Builds on Q2 and Q9.*
A shop has pricing rules: no discount, 10% off, buy-3-pay-for-2, and "£5 off orders over £50". Model the rules as a functional interface `PricingRule`, and implement each one as a lambda rather than a class. Store them in a `Map<String, PricingRule>`, and price a basket with each rule. Then combine two rules into one.
