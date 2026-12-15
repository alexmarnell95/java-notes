# Spring: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do core [reflection](../../../../../../core/src/main/java/features/reflection/questions/README.md) first. Its Q8 (a mini DI container) and Q9 (dynamic proxies) are small versions of what Spring does.

Each answer starts its own Spring container from `main`, so everything runs with a plain "Run" and no server. Q1–Q9 use plain Spring (`AnnotationConfigApplicationContext`). Q10 uses Spring Boot.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | IoC, dependency injection and the application context | Very easy | |
| 2 | `@Configuration` and `@Bean` | Easy | Q1 |
| 3 | Component scanning and constructor injection | Easy–medium | Q2 |
| 4 | Bean scopes: singleton and prototype | Medium | Q3 |
| 5 | Bean lifecycle: `@PostConstruct` and `@PreDestroy` | Easy–medium | Q3 |
| 6 | External configuration: `@Value`, `@PropertySource` and `Environment` | Easy–medium | Q2 |
| 7 | Profiles | Medium | Q6 |
| 8 | Proxies and `BeanPostProcessor`: how `@Transactional` works | Medium | Q3, reflection Q9 |
| 9 | Application events | Medium | Q3 |
| 10 | Putting it together: Spring Boot | Medium | Q3, Q6, Q9 |

---

## Q1: IoC, dependency injection and the application context
What do *inversion of control*, *dependency injection*, *bean* and *application context* mean? Create a context with one `Greeter` bean, get it from the context, and show that asking twice returns the same instance.

## Q2: `@Configuration` and `@Bean`
*Builds on Q1.*
Define a `PaymentService` that needs a `PaymentGateway`, wiring it with `@Bean` methods. Then add a *second* `PaymentGateway` bean:
- What error do you get when asking for "the" `PaymentGateway`?
- Fix it with `@Primary`, then choose the other bean with `@Qualifier`.

What are bean names, and where do they come from?

## Q3: Component scanning and constructor injection
*Builds on Q2.*
Annotate `OrderRepository`, `EmailNotifier` and `OrderService` with stereotypes (`@Repository`, `@Component`, `@Service`), and let Spring find them with `@ComponentScan`. Use constructor injection. What happens if a dependency is missing? Compare constructor, setter and field injection.

## Q4: Bean scopes: singleton and prototype
*Builds on Q3.*
Make a `ShoppingCart` bean with prototype scope and show that each `getBean` returns a new one. Inject it into a singleton `CheckoutService`: why do all checkouts then share one cart? Fix it with `ObjectProvider`.

## Q5: Bean lifecycle: `@PostConstruct` and `@PreDestroy`
*Builds on Q3.*
Print the order of events for a `ConnectionPool` bean: constructor, dependency injection, `@PostConstruct`, use, and `@PreDestroy`. Why open resources in `@PostConstruct` rather than the constructor? Does a prototype bean's `@PreDestroy` run?

## Q6: External configuration: `@Value`, `@PropertySource` and `Environment`
*Builds on Q2.*
Load `spring/app.properties` with `@PropertySource`, and inject values with `@Value`. Include:
- an `int`
- a default for a missing key
- a placeholder that refers to another property

Read a property through `Environment`. Show that a system property overrides the file.

## Q7: Profiles
*Builds on Q6.*
Provide a `FakePriceFeed` for the `dev` profile and a `LivePriceFeed` for `prod`. Start the context with each profile active, and with none. When are profiles a good idea, and when is a property enough?

## Q8: Proxies and `BeanPostProcessor`: how `@Transactional` works
*Builds on Q3 and [reflection Q9](../../../../../../core/src/main/java/features/reflection/questions/README.md).*
Create a `@Timed` annotation, and a `BeanPostProcessor` that wraps beans with `@Timed` methods in a JDK dynamic proxy that prints how long each call took. Show that the bean you get from the context is the proxy. Show that a `@Timed` method called from *inside* the same bean isn't timed. What does that mean for `@Transactional`?

## Q9: Application events
*Builds on Q3.*
When an order is placed, publish an `OrderPlaced` event. Two independent listeners react to it with `@EventListener`, one for email and one for stock. Control their order, and show which thread they run on. Why use events instead of calling the listeners directly?

## Q10: Putting it together: Spring Boot
*Builds on Q3, Q6 and Q9.*
Start a Spring Boot application with `SpringApplication`:
- Bind `shop.*` properties from `spring/shop.properties` into an immutable `@ConfigurationProperties` record.
- Run some startup code with a `CommandLineRunner`.

What do `@SpringBootApplication` and auto-configuration actually do?
