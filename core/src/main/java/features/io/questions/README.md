# I/O: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Work in a temporary directory (`Files.createTempDirectory`) so your code runs anywhere, and doesn't leave files behind.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Byte streams vs character streams | Very easy | |
| 2 | Reading and writing whole files | Easy | |
| 3 | `BufferedReader` and `BufferedWriter` | Easy | Q2 |
| 4 | `Files.lines` | Easy–medium | Q2 |
| 5 | Working with `Path` | Easy–medium | |
| 6 | Walking a directory tree | Medium | Q5 |
| 7 | Character encodings | Medium | Q1 |
| 8 | Binary data | Medium | Q1 |
| 9 | `ByteBuffer` and `FileChannel` | Medium | Q8 |
| 10 | Putting it together: a CSV report | Medium | Q3, Q4 |

---

All of these work in a temporary directory: create one with `Files.createTempDirectory("io-qN")`, and delete what you create at the end (in a `finally`), so running an answer leaves nothing behind.

## Q1: Byte streams vs character streams
What's the difference between `InputStream`/`OutputStream` and `Reader`/`Writer`? When would you use each? What's the bridge between them? How does `java.nio.file.Files` relate to the older `java.io` classes? Answer in comments.

In `main`, show the bridge: write `"héllo"` to a `ByteArrayOutputStream` through an `OutputStreamWriter` (UTF-8), print how many bytes that took, and read it back through an `InputStreamReader`.

## Q2: Reading and writing whole files
In a temp directory:
- write `"Hello, file!"` to `note.txt` with `Files.writeString`, then read it back with `Files.readString`
- write `List.of("one", "two", "three")` as lines to `list.txt` with `Files.write`, then read them back with `Files.readAllLines`
- append the line `"four"` to `list.txt` (`StandardOpenOption.APPEND`), and read the lines again

Which methods would you **not** use for a 2 GB file, and why?

The last read gives `[one, two, three, four]`.

## Q3: `BufferedReader` and `BufferedWriter`
*Builds on Q2.*
Write 1,000 lines (`"line number 1"` to `"line number 1000"`) to a file with `Files.newBufferedWriter` and `newLine()`. Then read it back line by line with `Files.newBufferedReader`, counting the lines and the words (split on whitespace), and print both counts (1000 lines, 3000 words).

Why does buffering matter? What happens if you forget to close a writer?

## Q4: `Files.lines`
*Builds on Q2.*
Write this log file:
```
10:00 INFO  started
10:01 ERROR disk full
10:02 WARN  slow request
10:03 ERROR disk full
10:04 ERROR timeout
```
Then, in a `try`-with-resources around `Files.lines`:
- count the lines containing `ERROR` (3)
- print the distinct error messages (the text after `"ERROR "`), sorted: `[disk full, timeout]`

Why must the stream from `Files.lines` be closed, unlike `list.stream()`?

## Q5: Working with `Path`
Use these `Path` operations and print each result:
- `Path.of("projects", "app").resolve("config").resolve("app.properties")`, then its `getParent()` and `getFileName()`
- `normalize()` on `projects/app/../lib/./x.jar`
- `relativize` from `projects/app` to that config path, and `toAbsolutePath()` on `projects/app`

Then, in a temp directory, use `Files` to create nested directories (`createDirectories`), and to copy, move and delete a file: create `a/b/data.txt` containing `"v1"`, copy it to `a/b/copy.txt`, move the copy to `moved.txt` in the temp directory, then delete everything. What happens if you `copy` `data.txt` onto the existing `copy.txt`? (Catch the exception, then do it again with `StandardCopyOption.REPLACE_EXISTING`.)

## Q6: Walking a directory tree
*Builds on Q5.*
Create this small tree in a temp directory:

| File | Contents |
|---|---|
| `readme.txt` | `hello` |
| `docs/guide.txt` | `a longer guide` |
| `docs/drafts/idea.txt` | `idea` |
| `docs/image.png` | `not really a png` |

Then:
- list the top directory's direct children with `Files.list` (`docs` and `readme.txt`)
- find all `.txt` files at any depth with `Files.walk` (3)
- add up their sizes (23 bytes), using a helper that hides the checked exception:
  ```java
  static long size(Path p)    // Files.size(p), wrapping IOException in UncheckedIOException
  ```

Delete the whole tree afterwards using `Files.walk`. Why do you need to delete the deepest paths first, and how do you get that order?

## Q7: Character encodings
*Builds on Q1.*
Write `"café – 10€"` to a file as UTF-8 (`Files.writeString(path, text, StandardCharsets.UTF_8)`), then read it back as ISO-8859-1. Print both, and the file's size in bytes. What do you see, and why? How do you avoid this?

## Q8: Binary data
*Builds on Q1.*
Write an `int` (42), a `double` (3.14), a `boolean` (true) and a `String` ("hello", with `writeUTF`) using a `DataOutputStream`, then read them back with a `DataInputStream`, in the same order. Print the values and the file size. Why is it that many bytes? What happens if you read them back in a different order (e.g. `readDouble` first)?

## Q9: `ByteBuffer` and `FileChannel`
*Builds on Q8.*
Write a helper to see a buffer's state:
```java
static void show(String label, ByteBuffer b)    // prints label, position, limit and capacity
```
`ByteBuffer.allocate(16)`, put a `long` (123456789) and an `int` (42) into it, `flip()` it, and write it to a file through a `FileChannel`. Then read the file back into a new buffer, `flip()` it, and read the `long` and `int` back. Call `show` after each step.

Explain `capacity`, `limit` and `position`, and what `flip()` and `clear()` do.

Expected states (position, limit; the capacity is always 16): new `0, 16`; after the puts `12, 16`; after `flip()` `0, 12`; after `clear()` `0, 16`.

## Q10: Putting it together: a CSV report
*Builds on Q3 and Q4.*
Write this `transactions.csv` (`date,account,amount`) into a temp directory:
```
date,account,amount
2026-01-01,ACC-2,100.50
2026-01-02,ACC-1,20.10
2026-01-02,ACC-2,-30.25
2026-01-03,ACC-3,oops
2026-01-04,ACC-1,0.20
```
Then, with a `BufferedReader` and `BufferedWriter`:
- skip the header, and total the amount per account in a `Map<String, BigDecimal>`. Use `BigDecimal` rather than `double` for money.
- skip bad lines with a warning that includes the line number, e.g. `warning: skipping line 5: 2026-01-03,ACC-3,oops`
- write `report.csv` (`account,total`), sorted by account
- print the report

Expected `report.csv`:
```
account,total
ACC-1,20.30
ACC-2,70.25
```
