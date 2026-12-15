# Mockito: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do [JUnit](../../junit/questions/README.md) first. Each answer is a JUnit test class with a `main` that runs it. Mockito works best loaded as a Java agent, so `main` restarts itself with `-javaagent:mockito-core.jar` (see [`support.JvmFlags`](../../support/JvmFlags.java)). In a Gradle project you'd add the agent to the `test` task's `jvmArgs`.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Mocks, stubs, spies and fakes | Very easy | [JUnit](../../junit/questions/README.md) |
| 2 | Stubbing return values and exceptions | Easy | Q1 |
| 3 | Verifying interactions | Easy–medium | Q1 |
| 4 | Argument matchers and `ArgumentCaptor` | Medium | Q2, Q3 |
| 5 | `@Mock`, `@InjectMocks` and strict stubs | Medium | Q4 |
| 6 | Spies and partial mocks | Medium | Q2 |
| 7 | Putting it together: testing an order service | Medium | Q5 |

---

## Q1: Mocks, stubs, spies and fakes
What are a *test double*, a *stub*, a *mock*, a *spy* and a *fake*? Why replace a real dependency in a unit test? Write a first test for a `WeatherAlert` that uses a mocked `WeatherService`, using `mock`, `when(...).thenReturn(...)` and `verify`.

## Q2: Stubbing return values and exceptions
*Builds on Q1.*
Stub:
- several consecutive return values
- an exception (`thenThrow`)
- a computed answer (`thenAnswer`)

What does an unstubbed method return? How do you stub a `void` method to throw?

## Q3: Verifying interactions
*Builds on Q1.*
Verify that a method was called once, `times(2)`, `never()` or `atLeastOnce()`. Check the order of two calls with `InOrder`, and that nothing else happened with `verifyNoMoreInteractions`. When is verifying a good idea, and when does it make tests brittle?

## Q4: Argument matchers and `ArgumentCaptor`
*Builds on Q2 and Q3.*
Stub and verify with `any()`, `anyString()`, `eq()` and `argThat()`. What's the rule about mixing matchers and plain values? Use an `ArgumentCaptor` to capture the `Email` object a service sent, and check its fields.

## Q5: `@Mock`, `@InjectMocks` and strict stubs
*Builds on Q4.*
Rewrite a test using `@ExtendWith(MockitoExtension.class)`, `@Mock` and `@InjectMocks`. Show what *strict stubs* do when a test stubs something it never uses.

## Q6: Spies and partial mocks
*Builds on Q2.*
Spy on a real `ArrayList`. Why does `when(spy.get(0)).thenReturn(...)` throw on an empty list, while `doReturn(...).when(spy).get(0)` works? When are spies a code smell?

## Q7: Putting it together: testing an order service
*Builds on Q5.*
An `OrderService` uses an `InventoryClient`, a `PaymentGateway` and an `OrderRepository`. Test:
- the happy path
- out of stock (no payment is taken)
- payment declined (stock is released and nothing is saved)

What should you *not* mock?
