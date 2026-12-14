# OOP principles: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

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

## Q1: The four principles
Name the four principles of object-oriented programming and describe each in a sentence or two. Then write a tiny example (e.g. animals that speak) that uses all four, and point out where each one appears.

## Q2: Encapsulation
Write a `BankAccount` class with an owner name and a balance.
- `deposit(amount)` and `withdraw(amount)` reject amounts that are zero or negative.
- `withdraw` rejects any amount larger than the balance.
- `getBalance()` returns the balance.

Code outside the class must not be able to change the balance except through `deposit` and `withdraw`. In `main`, show a successful deposit and withdrawal, and an over-withdrawal being rejected.

## Q3: Protecting a list field
Write a `Team` class with a name and a list of member names.
- `addMember(name)` rejects blank names and names already in the team.
- `getMembers()` returns the members.

Make sure code outside the class can't add or remove members any other way. For example, `team.getMembers().add("x")` must not change the team.

## Q4: Inheritance
*Builds on Q2.*
Create `SavingsAccount`, which extends your `BankAccount` from Q2 and adds:
- an annual interest rate, and `applyInterest()`, which adds one year's interest to the balance
- a minimum balance: `withdraw` must reject a withdrawal that would take the balance below it

Reuse `BankAccount`'s code rather than copying it. Don't change `BankAccount`'s `private` balance to make this easier.

## Q5: Abstraction
Write an abstract class `Shape` with:
- abstract methods `area()` and `perimeter()`
- a normal (concrete) method `describe()` that returns a string like `"Circle: area 3.14, perimeter 6.28"`

Then write `Circle` and `Rectangle` subclasses. What can't you do with an abstract class that you can do with a normal one?

## Q6: Polymorphism
*Builds on Q5.*
Using your shapes from Q5, write:
- `totalArea(List<Shape>)`, which returns the sum of all the areas
- `largest(List<Shape>)`, which returns the shape with the biggest area

Then add a new `Triangle` shape (equilateral, given its side length). Show that both methods work with triangles **without any changes to them**.

## Q7: Overloading vs overriding
*Builds on Q5.*
In one sentence each, explain the difference between overloading and overriding a method.

Then write two overloaded methods, `print(Shape)` and `print(Circle)`. Call them with a `Circle` stored in a `Circle` variable, and again with a `Circle` stored in a `Shape` variable. Also call `area()` through the `Shape` variable. For each call, which method runs, and does Java decide that when it compiles or when it runs?

## Q8: Interfaces
Write a `Payable` interface with `amountDue()` and `payee()`, plus a default method `summary()` that formats them into one line.

Implement it with two classes that are otherwise unrelated:
- `Invoice`: a supplier and an amount
- `Contractor`: a name, a day rate and the number of days worked

Write `totalDue(List<Payable>)`. Then explain when you'd choose an interface and when an abstract class.

## Q9: Composition over inheritance
Model a `Car` that has an `Engine`. Support a petrol engine and an electric engine, and let a car have its engine replaced after it's built (a conversion). `car.start()` should report which engine started.

Explain why `Car` *has an* `Engine` here, instead of `PetrolCar` and `ElectricCar` extending `Car`.

## Q10: Putting it together: payroll
*Builds on Q3, Q8 and Q9.*
Build a small payroll system:
- An abstract `Employee` with an id and a name, which implements `Payable` from Q8.
- `SalariedEmployee`: an annual salary, paid monthly (annual ÷ 12).
- `HourlyEmployee`: an hourly rate. `logHours(hours)` adds to this month's hours. Hours over 160 are paid at 1.5×.
- `Payroll`: holds any `Payable`s (employees, and also Q8's invoices and contractors). It has `add`, `total()` and `payslips()`, and doesn't expose its internal list (Q3).

In `main`, run a month's payroll. Then list where each of the four principles, and composition, appears in your design.
