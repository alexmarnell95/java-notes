# Reflection and annotations: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

The later questions build small versions of what frameworks like Spring, Hibernate Validator and Jackson do. That makes it much easier to see what's going on when you use those frameworks.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | The `Class` object | Very easy | |
| 2 | Fields, methods and constructors | Easy | Q1 |
| 3 | Creating objects and calling methods | Easy | Q2 |
| 4 | Private access with `setAccessible` | Easy–medium | Q2 |
| 5 | Built-in annotations, retention and target | Easy | |
| 6 | A custom annotation | Medium | Q3, Q5 |
| 7 | A mini validation framework | Medium | Q4, Q6 |
| 8 | A mini dependency-injection container | Medium | Q3, Q6 |
| 9 | Dynamic proxies | Medium | Q3 |
| 10 | Putting it together: records to JSON | Medium | Q2, Q6 |

---

## Q1: The `Class` object
Get the `Class` object for `String` in three different ways. For `ArrayList`, print:
- its simple and full names
- its superclass
- the interfaces it implements
- whether it's `public`, `final` or `abstract`

What is reflection, and what is it used for?

## Q2: Fields, methods and constructors
*Builds on Q1.*
For a small `Person` class of your own, list its fields (with types and modifiers), its methods and its constructors. What's the difference between `getMethods()` and `getDeclaredMethods()`?

## Q3: Creating objects and calling methods
*Builds on Q2.*
Using only reflection and the class name as a `String`:
- create a `Person` with its two-argument constructor
- call `greet(String)` on it
- call a `static` method

What happens if the method itself throws an exception?

## Q4: Private access with `setAccessible`
*Builds on Q2.*
Read and change a `private final` field of your own class using `setAccessible(true)`. Then try the same thing on a private field of `java.lang.String`. Why does that fail? Why is breaking encapsulation like this risky?

## Q5: Built-in annotations, retention and target
Explain what `@Override`, `@Deprecated`, `@SuppressWarnings`, `@FunctionalInterface` and `@SafeVarargs` do. What do `@Retention` (`SOURCE`, `CLASS`, `RUNTIME`) and `@Target` control? Show which annotations on a method can be seen through reflection at runtime.

## Q6: A custom annotation
*Builds on Q3 and Q5.*
Create a `@Command(name = "...", description = "...")` annotation for methods. Write a class with three annotated methods, and a small "command runner" that:
- finds them through reflection
- prints a help list
- runs one chosen by name

## Q7: A mini validation framework
*Builds on Q4 and Q6.*
Create `@NotBlank`, `@Min(value)` and `@MaxLength(value)` annotations for fields. Write `validate(Object)`, which checks every annotated field and returns a list of error messages, e.g. `"age must be >= 18 but was 16"`.

## Q8: A mini dependency-injection container
*Builds on Q3 and Q6.*
Create an `@Inject` annotation for constructors. Write a `Container` that builds an object graph with `get(Class<T>)`. For example, `OrderService` needs an `OrderRepository` and a `Notifier`, and the repository needs a `Database`.
- create each dependency by calling the annotated constructor
- reuse instances, so each one is a singleton
- detect circular dependencies

## Q9: Dynamic proxies
*Builds on Q3.*
Use `java.lang.reflect.Proxy` to wrap any interface implementation with logging and timing, without changing the original class. Apply it to a `PaymentService`. How do frameworks use this (e.g. Spring's `@Transactional`)? What's the limitation of JDK proxies?

## Q10: Putting it together: records to JSON
*Builds on Q2 and Q6.*
Write `toJson(Object)`, which turns any record into JSON using `getRecordComponents()`. It should handle:
- strings, numbers, booleans and `null`
- nested records and `List`s
- a custom `@JsonName("...")` annotation that renames a component
