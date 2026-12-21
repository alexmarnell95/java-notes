# Exceptions: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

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

## Q2: try / catch / finally
Write:
```java
static int parseOrDefault(String text, int defaultValue)
```
It returns the parsed `int`, or `defaultValue` if the text isn't a valid number (catch `NumberFormatException`). Add a `finally` block that prints a message, and show it runs both when parsing succeeds (`"42"`) and when it fails (`"abc"`).

## Q3: Catching several exception types
Write a method that returns a message describing the element at an index, parsed as an `int`:
```java
static String separateCatches(String[] values, int index)    // e.g. "value 42"
```
Handle these with a separate `catch` for each, returning a different message:
- an index out of range (`ArrayIndexOutOfBoundsException`): `"no element at index 5"`
- a value that isn't a number (`NumberFormatException`): `"not a number: abc"`
- a `null` array (`NullPointerException`): `"no array given"`

Then write `static String multiCatch(String[] values, int index)`, which handles the out-of-range and `null` cases in a single `catch` block. Why must a `catch (Exception e)` come after the more specific ones?

## Q4: try-with-resources
Write a resource that prints when it's opened and closed:
```java
static final class Resource implements AutoCloseable {
    Resource(String name)               // prints "open A"
    @Override public void close()       // prints "close A"
}
```
Open two (`A` and `B`) in one `try`-with-resources statement, then answer by running it:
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
    void withdraw(long amount) throws InsufficientFundsException
}
```
In `main`, catch it and print a helpful message using `shortfall()`. When should a custom exception be checked, and when unchecked?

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
If parsing fails, throw your `DataAccessException` **keeping the original `NumberFormatException` as its cause**. Load `"alice"` and `"bob"`, print the stack trace for `"bob"`, and point out the "Caused by" line.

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
static int swallowsException()      // the try block throws; the finally block does `return 42`
```
What does the caller get? Explain why you should never `return` (or `throw`) from a `finally` block.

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
It should throw an `IllegalStateException` with a clear message if `port` is missing, or if it isn't a number (keeping the cause). Show it with a good config (`"8080"`) and a bad one (`"eighty"`).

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
