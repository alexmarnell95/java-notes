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

## Q2: try / catch / finally
Write `parseOrDefault(String text, int defaultValue)`. It returns the parsed `int`, or `defaultValue` if the text isn't a valid number. Add a `finally` block that prints a message, and show it runs both when parsing succeeds and when it fails.

## Q3: Catching several exception types
Write a method that takes a `String[]` and an index, and returns the element at that index parsed as an `int`. Handle these separately, with a different message for each:
- an index out of range
- a value that isn't a number
- a `null` array

Then handle two of them in a single `catch` block. Why must a `catch (Exception e)` come after the more specific ones?

## Q4: try-with-resources
Write a class `Resource` that implements `AutoCloseable` and prints when it's opened and closed. Open two in one `try`-with-resources statement.
- In what order are they closed?
- Are they still closed if the body throws an exception?

## Q5: Custom exceptions
*Builds on Q1.*
Create a checked `InsufficientFundsException` that records the balance and the amount requested. Throw it from a `withdraw` method, and catch it to print a helpful message. When should a custom exception be checked, and when unchecked?

## Q6: Wrapping exceptions (chaining)
*Builds on Q5.*
Write a `UserRepository.load(String id)` method that reads a user's age from a `Map<String, String>` and parses it. If parsing fails, throw your own `DataAccessException` (unchecked), **keeping the original exception as its cause**. Print the stack trace and point out the "Caused by" line.

## Q7: Suppressed exceptions
*Builds on Q4.*
Make a resource whose `close()` throws an exception, and use it in a `try`-with-resources whose body also throws. Which exception reaches the `catch`? Where did the other one go? Print both.

## Q8: `return` inside `finally`
*Builds on Q2.*
Write a method whose `try` block throws an exception and whose `finally` block contains `return 42`. What does the caller get? Explain why you should never `return` (or `throw`) from a `finally` block.

## Q9: Fixing bad exception handling
*Builds on Q1–Q6.*
Rewrite this method so it handles errors properly, and list everything wrong with the original:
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

## Q10: Putting it together: parsing records
*Builds on Q5 and Q6.*
Parse lines like `"Alice,30"` into `Person(name, age)` records. Throw a custom `ParseException` that includes the **line number** and the bad line. Keep the original exception as the cause where there is one.

Then write two versions of `parseAll(List<String>)`:
1. *fail fast*: stop at the first bad line
2. *collect errors*: parse every good line, and return the people and the errors separately
