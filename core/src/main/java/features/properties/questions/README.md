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
Load this text into a `Properties` object from a `String`, and print every key and value:
```
# comment
name = Alice
! also a comment
path=C:\\temp
long.value=first part \
           second part
empty=
```
What does `getProperty` return for a missing key? How do you give it a default value?

## Q2: Loading from the classpath
*Builds on Q1.*
Load `app.properties` from the classpath (see the note above) and print `app.name` and `server.port`. Why load from the classpath rather than with a file path? What happens if the resource doesn't exist?

## Q3: System properties and environment variables
- Print the `java.version`, `user.home`, `os.name` and `line.separator` system properties.
- Read an environment variable that probably exists (`PATH`), and one that doesn't.
- Set a system property in code, and explain how to set one on the command line.

How are system properties and environment variables different?

## Q4: Typed, validated config
*Builds on Q2.*
Write an `AppConfig` class that wraps `Properties` and offers:
- `requireString`
- `getInt(key, default)`
- `getBoolean(key, default)`
- `getDuration(key)`, which understands values like `30s`, `500ms` and `2m`

Bad or missing values must fail **at startup**, with a message naming the key and the bad value.

## Q5: Saving properties, and encodings
*Builds on Q1.*
Save a `Properties` object containing `city=Zürich` to a file with `store()`, then load it back. Look at the file's contents. What happens to the non-ASCII character? What's the difference between `load(InputStream)` and `load(Reader)`? Is the key order preserved?

## Q6: Layered config
*Builds on Q2–Q4.*
Build a config where later sources override earlier ones:
1. `app.properties` (defaults)
2. `app-<env>.properties` (here, `env=dev`)
3. environment variables (`SERVER_PORT` overrides `server.port`)
4. system properties

Show which source each final value came from.

## Q7: `${placeholder}` substitution
*Builds on Q6.*
Expand `${...}` references, so that `db.url=jdbc:postgresql://${db.host}:${db.port}/notes` uses the resolved `db.host` (which differs in dev). Handle placeholders that refer to other placeholders. Throw a clear error for:
- a missing key
- a reference cycle (`a=${b}`, `b=${a}`)

## Q8: `ResourceBundle` for translations
*Builds on Q2.*
Use `messages.properties` and `messages_fr.properties` to print a greeting and an item count in English and French, filling in values with `MessageFormat`. What happens for a language with no file (e.g. German)?
