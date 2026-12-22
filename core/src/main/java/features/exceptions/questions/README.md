# Exceptions: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Checked vs unchecked | Very easy | |
| 2 | try / catch / finally | Easy | |
| 3 | Catching several exception types | Easy | Q2 |
| 4 | try-with-resources | Easy | |
| 5 | Custom exceptions | Easy–medium | Q1 |
| 6 | Wrapping exceptions (chaining) | Medium | Q5 |
| 7 | Suppressed exceptions | Medium | Q4 |
| 8 | `return` inside `finally` | Medium | Q2 |
| 9 | Fixing bad exception handling | Medium | Q1–Q6 |
| 10 | Putting it together: parsing records | Medium | Q5, Q6 |

---

## Q1: Checked vs unchecked
Draw (in a comment) the exception class hierarchy, starting from `Throwable`. What's the difference between a checked and an unchecked exception? Give two examples of each, and say what `Error` is for.

Show the difference in code with two methods:
```java
static void checked() throws java.io.IOException    // throws a checked exception: callers must catch or declare it
static void unchecked()                             // throws an unchecked one: nothing forces callers to handle it
```

Have `checked()` throw `new IOException("disk unavailable")` and `unchecked()` throw `new IllegalArgumentException("bad input")`. In `main`, call each one, catch its exception and print the message.

## Q2: try / catch / finally
Write:
```java
static int parseOrDefault(String text, int defaultValue)
```
It returns the parsed `int`, or `defaultValue` if the text isn't a valid number (catch `NumberFormatException`). Add a `finally` block that prints `finally ran for "<text>"`, and show it runs both when parsing succeeds (`"42"`) and when it fails (`"abc"`).

**Test data:**
```java
parseOrDefault("42", 0)     // 42
parseOrDefault("abc", 0)    // 0
parseOrDefault("", -1)      // -1
```

## Q3: Catching several exception types
Write a method that returns a message describing the element at an index, parsed as an `int`:
```java
static String separateCatches(String[] values, int index)    // e.g. "value 42"
```
Handle these with a separate `catch` for each, returning a different message:
- an index out of range (`ArrayIndexOutOfBoundsException`): `"no element at index 5"`
- a value that isn't a number (`NumberFormatException`): `"not a number: abc"`
- a `null` array (`NullPointerException`): `"no array given"`

Then write `static String multiCatch(String[] values, int index)`, which handles the out-of-range and `null` cases in a single `catch` block, returning `"nothing to read (<simple name of the exception's class>)"`. For a value that isn't a number, it returns `"not a number"`. Why must a `catch (Exception e)` come after the more specific ones?

**Test data:**
```java
String[] values = {"42", "abc"};
separateCatches(values, 0)    // value 42
separateCatches(values, 5)    // no element at index 5
separateCatches(values, 1)    // not a number: abc
separateCatches(null, 0)      // no array given
multiCatch(values, 0)         // value 42
multiCatch(values, 5)         // nothing to read (ArrayIndexOutOfBoundsException)
multiCatch(null, 0)           // nothing to read (NullPointerException)
```

## Q4: try-with-resources
Write a resource that prints when it's opened and closed:
```java
static final class Resource implements AutoCloseable {
    Resource(String name)               // prints "open A"
    @Override public void close()       // prints "close A"
}
```
Open two (`A` and `B`) in one `try`-with-resources statement. Run it twice: once with a body that just prints `"using A and B"`, and once with a body that prints that and then does `throw new IllegalStateException("boom")` (catch it and print its message). Then answer:
- In what order are they closed?
- Are they still closed if the body throws an exception?

## Q5: Custom exceptions
*Builds on Q1.*
Create a checked exception and an account that throws it:
```java
static final class InsufficientFundsException extends Exception {
    InsufficientFundsException(long balance, long requested)    // message: "insufficient funds: balance 5000, requested 8000"
    long shortfall()                                            // requested - balance
}
static final class Account {
    private long balance = 5_000;                                // in pence
    void withdraw(long amount) throws InsufficientFundsException    // if amount > balance
}
```
In `main`, call `withdraw(8_000)` on a new `Account`. Catch the exception, print its message, then print `You need another 3000p` using `shortfall()`. When should a custom exception be checked, and when unchecked?

## Q6: Wrapping exceptions (chaining)
*Builds on Q5.*
Write:
```java
static final class DataAccessException extends RuntimeException {
    DataAccessException(String message, Throwable cause)
}
record User(String id, int age) { }
static final class UserRepository {
    private final Map<String, String> ages = Map.of("alice", "30", "bob", "thirty");
    User load(String id)                // parses the age; on failure throws DataAccessException
}
```
If parsing fails, throw your `DataAccessException` with a message such as `could not load user bob`, **keeping the original `NumberFormatException` as its cause**. Load `"alice"` and `"bob"`, print the stack trace for `"bob"`, and point out the "Caused by" line.

**Test data:**
```java
UserRepository repository = new UserRepository();
repository.load("alice")    // User[id=alice, age=30]
repository.load("bob")      // throws DataAccessException
```

## Q7: Suppressed exceptions
*Builds on Q4.*
Make a resource whose `close()` throws an exception:
```java
static final class FaultyResource implements AutoCloseable {
    @Override public void close()       // throws IllegalStateException("close failed")
}
```
Use it in a `try`-with-resources whose body also throws (e.g. `new RuntimeException("body failed")`). Which exception reaches the `catch`? Where did the other one go? Print both (hint: `getSuppressed()`).

## Q8: `return` inside `finally`
*Builds on Q2.*
Write:
```java
static int swallowsException()      // the try block does `throw new IllegalStateException("lost")`; the finally block does `return 42`
```
Call it from `main` and print the result. What does the caller get? Explain why you should never `return` (or `throw`) from a `finally` block.

## Q9: Fixing bad exception handling
*Builds on Q1–Q6.*
List everything wrong with this method:
```java
public Integer readPort(Properties config) {
    try {
        return Integer.parseInt(config.getProperty("port"));
    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}
```
Then rewrite it as:
```java
static int readPort(Properties config)
```
It should throw an `IllegalStateException` with a clear message if `port` is missing, or if it isn't a number (keeping the cause). Test it with three `Properties` objects (set the value with `setProperty("port", ...)`):

| `port` | Result |
|---|---|
| `"8080"` | returns `8080` |
| `"eighty"` | throws `property 'port' must be a number, was 'eighty'` |
| not set | throws `missing required property 'port'` |

## Q10: Putting it together: parsing records
*Builds on Q5 and Q6.*
Parse lines like `"Alice,30"` into people, reporting the **line number** and the bad line on failure:
```java
record Person(String name, int age) { }

static final class ParseException extends Exception {
    ParseException(int lineNumber, String line, String problem, Throwable cause)    // cause may be null
    int lineNumber()
    // message, e.g.: "line 3: age is not a number in 'Bob,abc'"
}

static Person parseLine(int lineNumber, String line) throws ParseException
// "expected name,age" if there aren't exactly two parts; "age is not a number" (keeping the cause) if the age doesn't parse
```
Then write two ways to parse a whole list (line numbers start at 1):
```java
// 1. fail fast: stop at, and throw, the first bad line
static List<Person> parseAllOrFail(List<String> lines) throws ParseException

// 2. collect errors: parse every good line, and return the people and the errors separately
record ParseResult(List<Person> people, List<ParseException> errors) { }
static ParseResult parseAllCollectingErrors(List<String> lines)
```

**Test data:**
```java
List<String> lines = List.of("Alice,30", "Bob", "Carol,abc", "Dave,41");
parseLine(1, "Alice,30")                            // Person[name=Alice, age=30]
parseAllOrFail(lines);                              // throws ParseException: "line 2: expected name,age in 'Bob'"
parseAllCollectingErrors(lines).people()            // [Person[name=Alice, age=30], Person[name=Dave, age=41]]
parseAllCollectingErrors(lines).errors().size()     // 2
parseAllCollectingErrors(lines).errors().get(1).getMessage()    // line 3: age is not a number in 'Carol,abc'
```
