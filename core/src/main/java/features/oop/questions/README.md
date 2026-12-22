# OOP principles: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.

Put the classes each answer needs inside that question's file as nested `static` classes. A later question can then reuse them, e.g. `Q4` uses `Q2.BankAccount`. Store money as a `long` number of pence.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | The four principles | Very easy | |
| 2 | Encapsulation | Easy | |
| 3 | Protecting a list field | Easy | |
| 4 | Inheritance | Easy | Q2 |
| 5 | Abstraction | Easy | |
| 6 | Polymorphism | Easy–medium | Q5 |
| 7 | Overloading vs overriding | Easy–medium | Q5 |
| 8 | Interfaces | Medium | |
| 9 | Composition over inheritance | Medium | |
| 10 | Putting it together: payroll | Medium | Q3, Q8, Q9 |

---

Money in these questions is stored as a `long` number of **pence** (e.g. `10_000` = £100.00), never as a `double`: a `double` can't store most decimal amounts exactly.

## Q1: The four principles
Name the four principles of object-oriented programming and describe each in a sentence or two (as a comment). Then write a tiny example that uses all four, and point out where each one appears:
```java
abstract static class Animal {
    private final String name;
    Animal(String name)
    String name()
    abstract String speak();          // e.g. "Woof"
}
static final class Dog extends Animal { ... }
static final class Cat extends Animal { ... }
```
In `main`, put `new Dog("Rex")` and `new Cat("Tom")` in a `List<Animal>` and print `name() + " says " + speak()` for each: `Rex says Woof`, then `Tom says Meow`.

## Q2: Encapsulation
Write a bank account whose balance can only change through its methods:
```java
static class BankAccount {                    // not final: Q4 extends it
    private final String owner;
    private long balance;                     // in pence, starts at 0
    BankAccount(String owner)                 // IllegalArgumentException if the owner is null or blank
    public void deposit(long amount)          // IllegalArgumentException if amount <= 0
    public void withdraw(long amount)         // IllegalArgumentException if amount <= 0;
                                              // IllegalStateException if amount > balance
    public long getBalance()
    public String getOwner()
}
```
The same "must be positive" check is needed twice: put it in a `private static void requirePositive(long amount)` helper. In `main`, show a successful deposit and withdrawal, and an over-withdrawal being rejected (catch and print the exception).

**Test data:**
```java
BankAccount account = new BankAccount("Alice");
account.deposit(10_000);
account.withdraw(2_500);
account.getBalance()              // 7500
account.withdraw(1_000_000);      // throws IllegalStateException
account.deposit(0);               // throws IllegalArgumentException
account.getBalance()              // 7500: unchanged by the rejected calls
new BankAccount(" ");             // throws IllegalArgumentException
```

## Q3: Protecting a list field
Write:
```java
static final class Team {
    private final String name;
    private final List<String> members = new ArrayList<>();
    Team(String name)
    public void addMember(String member)      // IllegalArgumentException if blank, or already in the team
    public List<String> getMembers()          // must not let callers change the team
    public String getName()
}
```
Make sure code outside the class can't add or remove members any other way. In `main`, show that `team.getMembers().add("x")` fails (or at least doesn't change the team), and that a duplicate member is rejected.

**Test data:**
```java
Team team = new Team("Platform");
team.addMember("Alice");
team.addMember("Bob");
team.addMember("Bob");             // throws IllegalArgumentException
team.addMember(" ");               // throws IllegalArgumentException
team.getMembers().add("x");        // throws an exception, or changes only a copy
team.getMembers()                  // [Alice, Bob]
```

## Q4: Inheritance
*Builds on Q2.*
Create a subclass of Q2's account:
```java
static final class SavingsAccount extends Q2.BankAccount {
    private final double annualInterestRate;  // e.g. 0.05 for 5%
    private final long minimumBalance;        // in pence
    SavingsAccount(String owner, double annualInterestRate, long minimumBalance)
                                              // IllegalArgumentException if either is negative
    @Override public void withdraw(long amount)   // IllegalStateException if it would go below the minimum balance
    public void applyInterest()               // adds one year's interest to the balance
}
```
Reuse `BankAccount`'s code rather than copying it (`super(...)`, `super.withdraw(...)`, `deposit(...)`). Don't change `BankAccount`'s `private` balance to make this easier.

In `main`: create `new SavingsAccount("Bob", 0.05, 1_000)`, then:

**Test data:**
```java
SavingsAccount savings = new SavingsAccount("Bob", 0.05, 1_000);
savings.deposit(10_000);
savings.applyInterest();
savings.getBalance()         // 10500
savings.withdraw(10_000);    // throws IllegalStateException: it would leave 500, below the minimum of 1000
savings.withdraw(500);
savings.getBalance()         // 10000
```

## Q5: Abstraction
Write:
```java
abstract static class Shape {
    private final String name;
    protected Shape(String name)
    abstract double area();
    abstract double perimeter();
    String describe()                         // e.g. "Circle: area 3.14, perimeter 6.28" (2 decimal places)
    String name()
}
static final class Circle extends Shape { Circle(double radius) }
static final class Rectangle extends Shape { Rectangle(double width, double height) }
```
Print `describe()` for `new Circle(1)` and `new Rectangle(2, 3)`, both stored in `Shape` variables. What can't you do with an abstract class that you can do with a normal one?

**Test data:**
```java
Shape circle = new Circle(1);
Shape rectangle = new Rectangle(2, 3);
circle.describe()       // Circle: area 3.14, perimeter 6.28
rectangle.describe()    // Rectangle: area 6.00, perimeter 10.00
```

## Q6: Polymorphism
*Builds on Q5.*
Using your shapes from Q5, write:
```java
static double totalArea(List<Q5.Shape> shapes)     // the sum of all the areas
static Q5.Shape largest(List<Q5.Shape> shapes)     // the shape with the biggest area
```
Then add a new shape:
```java
static final class Triangle extends Q5.Shape {     // equilateral
    Triangle(double side)                          // area = sqrt(3) / 4 x side², perimeter = 3 x side
}
```
Show that both methods work with triangles **without any changes to them**.

**Test data:**
```java
List<Q5.Shape> shapes = List.of(new Q5.Circle(1), new Q5.Rectangle(2, 3), new Triangle(4));
String.format("%.2f", totalArea(shapes))    // 16.07
largest(shapes).name()                      // Triangle
```

## Q7: Overloading vs overriding
*Builds on Q5.*
In one sentence each (as a comment), explain the difference between overloading and overriding a method.

Then write two overloaded methods:
```java
static String print(Q5.Shape shape)      // "print(Shape) -> " + shape.describe()
static String print(Q5.Circle circle)    // "print(Circle) -> " + circle.describe()
```
Create one `new Q5.Circle(1)`. Call `print` with it stored in a `Q5.Circle` variable, and again with it stored in a `Q5.Shape` variable. Also call `area()` through the `Shape` variable. For each call, which method runs, and does Java decide that when it compiles or when it runs?

## Q8: Interfaces
Write:
```java
interface Payable {
    long amountDue();                         // in pence
    String payee();
    default String summary()                  // one line, e.g. "Office Supplies Ltd (invoice)  GBP     123.45"
}
```
Hint for `summary()`: `String.format("%-30s GBP %,10.2f", payee(), amountDue() / 100.0)`.

Implement it with two classes that are otherwise unrelated:
```java
static final class Invoice implements Payable {
    Invoice(String supplier, long amount)     // payee() is e.g. "Office Supplies Ltd (invoice)"
}
static final class Contractor implements Payable {
    Contractor(String name, long dayRate)     // payee() is e.g. "Dave (contractor)"
    public void logDays(int days)             // adds to the days worked
}
```
Then write:
```java
static long totalDue(List<Payable> payables)
```
Print each `summary()` and the total. Then explain when you'd choose an interface and when an abstract class.

**Test data:**
```java
Contractor dave = new Contractor("Dave", 50_000);    // £500 a day
dave.logDays(3);
List<Payable> payables = List.of(new Invoice("Office Supplies Ltd", 12_345), dave);
totalDue(payables)     // 162345
```

Expected output, with the total formatted the same way:
```
Office Supplies Ltd (invoice)  GBP     123.45
Dave (contractor)              GBP   1,500.00
Total: GBP 1,623.45
```

## Q9: Composition over inheritance
Model a car that *has* an engine, which can be replaced after the car is built (a conversion):
```java
interface Engine {
    String start();                           // e.g. "petrol engine: vroom"
}
static final class PetrolEngine implements Engine { ... }
static final class ElectricEngine implements Engine { ... }   // "electric engine: whirr"

static final class Car {
    private final String model;
    private Engine engine;
    Car(String model, Engine engine)
    public String start()                     // "Mini started with petrol engine: vroom"
    public void replaceEngine(Engine newEngine)
}
```
Start `new Car("Mini", new PetrolEngine())`, replace its engine with a `new ElectricEngine()`, and start it again. Explain why `Car` *has an* `Engine` here, instead of `PetrolCar` and `ElectricCar` extending `Car`.

## Q10: Putting it together: payroll
*Builds on Q3, Q8 and Q9.*
Build a small payroll system:
```java
abstract static class Employee implements Q8.Payable {
    private final String id;
    private final String name;
    protected Employee(String id, String name)
    @Override public String payee()           // e.g. "Alice (E001)"
    // amountDue() is left to the subclasses
}
static final class SalariedEmployee extends Employee {
    SalariedEmployee(String id, String name, long annualSalary)   // pence; paid monthly: annual / 12
}
static final class HourlyEmployee extends Employee {
    HourlyEmployee(String id, String name, long hourlyRate)       // pence
    public void logHours(int hours)           // ADDS to this month's hours; IllegalArgumentException if hours <= 0
    // hours over 160 are paid at 1.5x
}
static final class Payroll {
    public void add(Q8.Payable payee)
    public List<Q8.Payable> payees()          // must not expose the internal list (Q3)
    public long total()
    public List<String> payslips()            // one summary() per payee
}
```
In `main`, run a month's payroll for:
- Alice, salaried at £48,000 a year (`4_800_000`)
- Carol, hourly at £20 (`2_000`), who logs 150 hours and then 20 more
- Q8's contractor Dave (£500 a day, 2 days)
- an invoice from "Office Supplies Ltd" for £123.45

Print the payslips and the total (expected: £8,623.45). Then list where each of the four principles, and composition, appears in your design.

Expected payslips:
```
Alice (E001)                   GBP   4,000.00
Carol (E002)                   GBP   3,500.00
Dave (contractor)              GBP   1,000.00
Office Supplies Ltd (invoice)  GBP     123.45
```
