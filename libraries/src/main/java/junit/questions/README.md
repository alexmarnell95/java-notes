# JUnit: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Each answer *is* a test class. Run its `main` (which uses [`support.TestRunner`](../../support/TestRunner.java)), or click the green arrow next to any `@Test` in IntelliJ. In a real project, tests live in `src/test/java` and run with `./gradlew test`.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | A first test | Very easy | |
| 2 | Assertions | Easy | Q1 |
| 3 | Test lifecycle, `@DisplayName` and `@Nested` | Easy–medium | Q1 |
| 4 | Parameterized tests | Medium | Q2 |
| 5 | Exceptions, timeouts, disabling and assumptions | Easy–medium | Q2 |
| 6 | Testing code that uses time: injecting a `Clock` | Medium | Q3 |
| 7 | Testing file code with `@TempDir` | Easy–medium | Q3 |
| 8 | Putting it together: testing a bank account | Medium | Q3, Q4, Q5 |

---

## Q1: A first test
What is a unit test? What are the JUnit Platform and JUnit Jupiter? Write a test for a `Calculator.add` method using the *arrange, act, assert* pattern.

## Q2: Assertions
*Builds on Q1.*
Use `assertEquals` (with a message and with a delta for doubles), `assertTrue`, `assertNull`, `assertSame`, `assertIterableEquals` and `assertAll`. Why is `assertAll` useful? What does a failure message look like?

## Q3: Test lifecycle, `@DisplayName` and `@Nested`
*Builds on Q1.*
Print when `@BeforeAll`, `@BeforeEach`, `@AfterEach` and `@AfterAll` run. Show that JUnit creates a new instance of the test class for every test. Use `@DisplayName` and `@Nested` to group tests for a `Stack` by situation ("when empty", "after pushing").

## Q4: Parameterized tests
*Builds on Q2.*
Test one method against many inputs using `@ValueSource`, `@CsvSource` and `@MethodSource`. When should you use a parameterized test instead of several separate tests?

## Q5: Exceptions, timeouts, disabling and assumptions
*Builds on Q2.*
Test that invalid input throws the right exception with the right message. Use `assertTimeout` and `@Timeout`. Disable a test with `@Disabled`. Skip a test with `assumeTrue` when a condition isn't met. What's the difference between a failed, a skipped and an aborted test?

## Q6: Testing code that uses time: injecting a `Clock`
*Builds on Q3.*
A `DiscountService` gives 10% off at weekends. Why is it hard to test if it calls `LocalDate.now()`? Change it to take a `Clock`, and test both a Saturday and a Monday with `Clock.fixed`.

## Q7: Testing file code with `@TempDir`
*Builds on Q3.*
Test a class that saves and loads a list of names, using `@TempDir`, so every test gets a clean folder that JUnit deletes afterwards.

## Q8: Putting it together: testing a bank account
*Builds on Q3, Q4 and Q5.*
Write a well-organised test class for a `BankAccount` with `deposit`, `withdraw` and `transfer`. Use `@Nested` groups, a parameterized test for invalid amounts, and exception tests. Which cases should *always* be tested?
