# Reflection and annotations: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.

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
Get the `Class` object for `String` in three different ways (`String.class`, `"x".getClass()` and `Class.forName("java.lang.String")`) and show that they're the same object. For `ArrayList`, print:
- its simple and full names
- its superclass
- the interfaces it implements
- whether it's `public`, `final` or `abstract` (hint: `Modifier`)

What is reflection, and what is it used for?

## Q2: Fields, methods and constructors
*Builds on Q1.*
Write a small class to inspect:
```java
public static class Person {
    private final String name;
    private int age;
    public static int created;

    public Person(String name, int age)
    private Person()
    public String greet(String other)    // "Hi <other>, I'm <name>"
    public int getAge()
    private void birthday()
    public static String species()       // "human"
}
```
List its declared fields (with types and modifiers), its declared methods and its constructors (with parameter types). This helper keeps the output short:
```java
static String mods(Set<AccessFlag> flags)    // e.g. "private final" (from field.accessFlags())
```
What's the difference between `getMethods()` and `getDeclaredMethods()`? Print the count of each.

## Q3: Creating objects and calling methods
*Builds on Q2.*
Using only reflection, starting from the class name as a `String` (`Class.forName("features.reflection.questions.answers.Q2$Person")`: note the `$` for a nested class):
- create a `Person` (`"Alice"`, 30) with its two-argument constructor
- call `greet("Bob")` on it: `Hi Bob, I'm Alice`
- call the `static` method `species()` (pass `null` as the object): `human`

Then add:
```java
public static class Calculator {
    public int divide(int a, int b)    // a / b: throws ArithmeticException when b is 0
}
```
Call `divide(10, 2)` and `divide(1, 0)` through reflection. What exception do you catch for the second call, and how do you get the real one?

## Q4: Private access with `setAccessible`
*Builds on Q2.*
Write:
```java
static final class Secret {
    private String code = "original";
    String code()
}
```
Use `getDeclaredField("code")` and `setAccessible(true)` to read the private field (`original`) and change it to `"changed"`, then print `code()` to show the change. Then try `setAccessible(true)` on `String`'s private `value` field and catch the exception. Why does that fail? Why is breaking encapsulation like this risky?

## Q5: Built-in annotations, retention and target
Explain (in a comment) what `@Override`, `@Deprecated`, `@SuppressWarnings`, `@FunctionalInterface` and `@SafeVarargs` do. What do `@Retention` (`SOURCE`, `CLASS`, `RUNTIME`) and `@Target` control?

Then write a `static class Demo` whose `toString()` has `@Override`, `@Deprecated` and `@SuppressWarnings("unused")`. Get that method with reflection and print the annotations returned by `getAnnotations()`. Which ones can be seen at runtime, and why?

## Q6: A custom annotation
*Builds on Q3 and Q5.*
Create an annotation for methods, visible at runtime:
```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface Command {
    String name();
    String description() default "";
}
```
Write `public static class Tools` with four methods that return a `String`:

| Command | Description | Returns |
|---|---|---|
| `hello` | `say hello` | `"Hello!"` |
| `time` | `show the time` | the current time, e.g. `LocalTime.now().toString()` |
| `dice` | (none) | `"rolled "` and a random number from 1 to 6 |
| not annotated: a method called `helper` | | `"never listed"` | Then write:
```java
static Map<String, Method> scan(Class<?> type)    // command name -> method, for every @Command method, sorted by name
```
In `main`: print a help list (name and description), then run the commands `"hello"`, `"dice"` and `"nope"` by name, printing each result or "no such command".

The help list should show `dice`, `hello` and `time`, in that order, and not `helper`.

## Q7: A mini validation framework
*Builds on Q4 and Q6.*
Create three runtime annotations for fields: `@NotBlank`, `@Min(long value)` and `@MaxLength(int value)`. Use them on:
```java
static final class SignUp {
    @NotBlank @MaxLength(10) private final String username;
    @Min(18) private final int age;
    @NotBlank private final String email;
    SignUp(String username, int age, String email)
}
```
Then write:
```java
static List<String> validate(Object target) throws IllegalAccessException
// checks every annotated field of target's class; returns messages such as
// "email must not be blank", "username must be at most 10 characters but was 21", "age must be >= 18 but was 16"
```
A `null` counts as blank.

**Test data:**
```java
validate(new SignUp("alice", 30, "alice@example.com"))         // []
validate(new SignUp("averyveryverylongname", 16, " ")).size()  // 3: one for each field
```

## Q8: A mini dependency-injection container
*Builds on Q3 and Q6.*
Create an `@Inject` annotation for constructors (runtime, `ElementType.CONSTRUCTOR`), and these classes, each with one `@Inject` constructor that prints `"creating <Name>"`:
```java
public static class Database { public Database() }
public static class OrderRepository { public OrderRepository(Database db) }
public static class Notifier { public Notifier() }
public static class OrderService { public OrderService(OrderRepository repository, Notifier notifier) }
```
Write a container:
```java
static final class Container {
    <T> T get(Class<T> type)
}
```
- `get` finds the `@Inject` constructor, gets each parameter from the container first (recursively), then calls it
- it reuses instances, so each class is created once (a singleton). Calling `get(OrderService.class)` twice gives the same object.
- it detects circular dependencies: for `ChickenA(EggB b)` and `EggB(ChickenA a)`, throw an `IllegalStateException` whose message shows the circle, e.g. `circular dependency: [ChickenA, EggB] -> ChickenA`

`get(OrderService.class)` should print `creating Database`, `creating OrderRepository`, `creating Notifier` and `creating OrderService`, in that order. Getting `OrderRepository.class` afterwards prints nothing, and returns the same object the service has.

## Q9: Dynamic proxies
*Builds on Q3.*
Given:
```java
interface PaymentService {
    String pay(String account, long amount);       // "paid 500 from ACC-1"; IllegalArgumentException("amount must be positive") if amount <= 0
    void refund(String account, long amount);
}
static final class RealPaymentService implements PaymentService { ... }
```
write:
```java
static <T> T withLogging(T target, Class<T> iface)
// a java.lang.reflect.Proxy that prints "-> method[args]" before each call, and
// "<- method returned X in N us" or "<- method threw E" after it; exceptions still reach the caller
```
Wrap a `RealPaymentService`, call `pay("ACC-1", 500)`, `refund("ACC-1", 100)` and a failing `pay("ACC-1", -1)`, and print the proxy's class name. How do frameworks use this (e.g. Spring's `@Transactional`)? What's the limitation of JDK proxies?

Expected (the times will vary):
```
-> pay[ACC-1, 500]
<- pay returned paid 500 from ACC-1 in 120 us
-> refund[ACC-1, 100]
<- refund returned null in 15 us
-> pay[ACC-1, -1]
<- pay threw java.lang.IllegalArgumentException: amount must be positive
```

## Q10: Putting it together: records to JSON
*Builds on Q2 and Q6.*
Write:
```java
static String toJson(Object value) throws ReflectiveOperationException
```
which turns any record into JSON using `getRecordComponents()` and each component's accessor. It should handle:
- strings (in quotes, with any `"` inside written as `\"`), numbers, booleans and `null`
- nested records and `List`s
- a custom runtime annotation on record components, `@JsonName("...")`, that renames a component in the output

Test it with:
```java
record Address(String street, String city) { }
record Customer(@JsonName("customer_id") long id, String name, boolean active, Address address,
                List<String> tags, String nickname) { }
```
The output has no spaces between items:

**Test data:**
```java
Customer customer = new Customer(42, "Alice \"Al\" Smith", true,
        new Address("1 High St", "London"), List.of("vip", "early"), null);
toJson(customer)
// {"customer_id":42,"name":"Alice \"Al\" Smith","active":true,"address":{"street":"1 High St","city":"London"},"tags":["vip","early"],"nickname":null}
toJson(List.of(new Address("a", "b"), new Address("c", "d")))
// [{"street":"a","city":"b"},{"street":"c","city":"d"}]
```
