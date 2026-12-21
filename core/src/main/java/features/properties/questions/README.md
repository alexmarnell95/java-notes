# Properties and configuration: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Gradle only puts non-Java files on the classpath if they're under `src/main/resources`. So this topic's `.properties` files are in [`core/src/main/resources/features/properties/`](../../../../resources/features/properties/), not next to the code.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | The `.properties` format | Very easy | |
| 2 | Loading from the classpath | Easy | Q1 |
| 3 | System properties and environment variables | Easy | |
| 4 | Typed, validated config | Easy–medium | Q2 |
| 5 | Saving properties, and encodings | Easy–medium | Q1 |
| 6 | Layered config | Medium | Q2–Q4 |
| 7 | `${placeholder}` substitution | Medium | Q6 |
| 8 | `ResourceBundle` for translations | Medium | Q2 |

---

## Q1: The `.properties` format
Load this text into a `Properties` object from a `String` (with `props.load(new StringReader(text))`), and print every key and value as `key -> [value]` (the brackets show any spaces):
```
# comment
name = Alice
! also a comment
path=C:\\temp
long.value=first part \
           second part
empty=
```
What does `getProperty` return for a missing key? How do you give it a default value? Show both.

## Q2: Loading from the classpath
*Builds on Q1.*
Write a reusable loader:
```java
static Properties loadFromClasspath(String resource)
// e.g. loadFromClasspath("/features/properties/app.properties"); reads it as UTF-8;
// throws IllegalStateException("resource not found on classpath: ...") if it doesn't exist
```
Use it to load `app.properties` (see the note above), and print `app.name` and `server.port`. Then show what happens for a resource that doesn't exist. Why load from the classpath rather than with a file path?

## Q3: System properties and environment variables
- Print the `java.version`, `user.home`, `os.name` and `line.separator` system properties (print `System.lineSeparator().length()` rather than the separator itself, which would just print a blank line).
- Read an environment variable that probably exists (`PATH`, shortened), and one that doesn't (`System.getenv` returns `null`).
- Set a system property in code with `System.setProperty`, read it back, read a missing one with a default, and explain (in a comment) how to set one on the command line.

How are system properties and environment variables different?

## Q4: Typed, validated config
*Builds on Q2.*
Write a wrapper that turns strings into checked, typed values:
```java
static final class AppConfig {
    AppConfig(Properties props)
    String requireString(String key)                        // missing -> error
    int getInt(String key, int defaultValue)                // missing -> default; not a number -> error
    boolean getBoolean(String key, boolean defaultValue)    // only "true" or "false" allowed
    Duration getDuration(String key)                        // "500ms", "30s", "2m" or "1h"
}
```
Every error is an `IllegalStateException` whose message names the key and the bad value, e.g. `config 'server.port' must be an integer, was 'eighty'`, keeping the original exception as the cause where there is one.

In `main`, build a valid config and print each typed value. Then show each kind of error. Why should config fail **at startup**?

## Q5: Saving properties, and encodings
*Builds on Q1.*
Put `city=Zürich` (and a couple of other keys) in a `Properties` object and save it twice to temp files: once with `store(OutputStream, comment)` and once with `store(Writer, comment)` using a UTF-8 writer. Look at each file's raw contents: how is the `ü` written in each? Then load one back and check `city` survived the round trip.

What's the difference between `load(InputStream)` and `load(Reader)`? Is the key order preserved?

## Q6: Layered config
*Builds on Q2–Q4.*
Build a config where later sources override earlier ones, recording where each value came from:
```java
record Value(String value, String source) { }

static Map<String, Value> resolve(String env, Map<String, String> environment, Properties systemProps)
// 1. app.properties (defaults)
// 2. app-<env>.properties (here env = "dev")
// 3. environment variables: SERVER_PORT overrides server.port (upper-case, '.' -> '_')
// 4. system properties: -Dserver.port overrides everything
```
Pass the environment and system properties in as parameters (rather than reading `System.getenv()` directly), so you can test it with made-up values, e.g. `Map.of("SERVER_PORT", "9090")`. Print each final key, value and source, e.g. `server.port = 9090 (from env SERVER_PORT)`.

## Q7: `${placeholder}` substitution
*Builds on Q6.*
Expand `${...}` references, so that `db.url=jdbc:postgresql://${db.host}:${db.port}/notes` uses the resolved `db.host` (which differs in dev):
```java
static String resolve(String key, Properties props)    // the fully expanded value of key
```
Placeholders can refer to other placeholders, so resolve them recursively (a private overload that also takes a `Deque<String>` of the keys being resolved helps). Throw an `IllegalStateException` with a clear message for:
- a missing key: `unknown placeholder ${db.name}`
- a reference cycle (`a=${b}`, `b=${a}`): `placeholder cycle: a -> b -> a`

Hint: `Pattern.compile("\\$\\{([^}]+)}")` finds the placeholders.

## Q8: `ResourceBundle` for translations
*Builds on Q2.*
Using the `messages.properties` and `messages_fr.properties` files (see the note above), write:
```java
static String message(Locale locale, String key, Object... args)
// ResourceBundle.getBundle("features.properties.messages", locale), then MessageFormat to fill in {0}
```
Print the greeting (for `"Alice"`) and the item count (for `1234`) in English, French and German. Set `Locale.setDefault(Locale.ENGLISH)` first. What happens for German, which has no file? How does `MessageFormat` format `1234` in each language?
