# Jackson: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

These use **Jackson 3** (package `tools.jackson`), which Spring Boot 4 uses. The annotations kept their old package, `com.fasterxml.jackson.annotation`. Differences from Jackson 2, which you'll still meet in older code, are noted in the answers.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Objects to JSON and back | Very easy | |
| 2 | Lists, maps and generic types | Easy | Q1 |
| 3 | Annotations: renaming, ignoring and formatting fields | Easy–medium | Q1 |
| 4 | Unknown, missing and null fields | Medium | Q3 |
| 5 | The tree model: `JsonNode` | Easy–medium | Q2 |
| 6 | Polymorphic types with a sealed interface | Medium | Q3 |
| 7 | Putting it together: a small JSON file store | Medium | Q2, Q4 |

---

## Q1: Objects to JSON and back
What is JSON, and what does Jackson do? Create a `JsonMapper`, write a record to a JSON string, then read it back. Pretty-print it too. Why should you create one mapper and reuse it?

## Q2: Lists, maps and generic types
*Builds on Q1.*
Read a JSON array into a `List<Order>`. Why doesn't `readValue(json, List.class)` give you `Order` objects? Fix it with a `TypeReference`. Read a JSON object into a `Map<String, Integer>`.

## Q3: Annotations: renaming, ignoring and formatting fields
*Builds on Q1.*
- Map a JSON field called `user_name` to a Java field called `userName`.
- Never write a `password` field.
- Leave out null fields.
- Write a `LocalDate` and an `Instant`.

## Q4: Unknown, missing and null fields
*Builds on Q3.*
What happens when the JSON has an extra field, is missing a field, or has `null` for an `int`? How does Jackson 3 differ from Jackson 2 here? Make the mapper strict about unknown fields.

## Q5: The tree model: `JsonNode`
*Builds on Q2.*
Read JSON you don't have a class for, as a tree. Read nested values safely with `path` and `at("/a/b")`. Build and change a tree with `ObjectNode`. When is the tree model better than binding to classes?

## Q6: Polymorphic types with a sealed interface
*Builds on Q3.*
A `Shape` is a `Circle` or a `Rectangle`. Write a `List<Shape>` to JSON with a `"type"` field, and read it back into the right classes. Then use a `switch` with record patterns on the result.

## Q7: Putting it together: a small JSON file store
*Builds on Q2 and Q4.*
Save and load a list of `Task` records to a JSON file. Handle a missing file, and a file containing invalid JSON. What exception type does Jackson 3 throw?
