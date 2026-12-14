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

## Q1: Byte streams vs character streams
What's the difference between `InputStream`/`OutputStream` and `Reader`/`Writer`? When would you use each? What's the bridge between them? How does `java.nio.file.Files` relate to the older `java.io` classes?

## Q2: Reading and writing whole files
In a temp directory:
- write a `String` to a file, then read it back
- write a `List<String>` as lines, then read them back
- append one more line

Which methods would you **not** use for a 2 GB file, and why?

## Q3: `BufferedReader` and `BufferedWriter`
*Builds on Q2.*
Write 1,000 lines to a file with a `BufferedWriter`. Then read it back line by line with a `BufferedReader`, counting the lines and words. Why does buffering matter? What happens if you forget to close a writer?

## Q4: `Files.lines`
*Builds on Q2.*
Write a small log file, then use `Files.lines` to:
- count the `ERROR` lines
- print the distinct error messages

Why must the stream from `Files.lines` be closed, unlike `list.stream()`?

## Q5: Working with `Path`
Use these `Path` operations and print each result:
- `resolve`, `getParent`, `getFileName`
- `normalize` (on a path containing `..`)
- `relativize`, `toAbsolutePath`

Then use `Files` to create nested directories, and to copy, move and delete a file. What happens if you `copy` onto an existing file?

## Q6: Walking a directory tree
*Builds on Q5.*
Create a small tree of files, then:
- list a directory's direct children with `Files.list`
- find all `.txt` files at any depth with `Files.walk`
- add up their sizes

Delete the whole tree afterwards. Why do you need to delete the deepest paths first?

## Q7: Character encodings
*Builds on Q1.*
Write `"café – 10€"` to a file as UTF-8, then read it back as ISO-8859-1. What do you see, and why? How do you avoid this?

## Q8: Binary data
*Builds on Q1.*
Write an `int`, a `double`, a `boolean` and a `String` with `DataOutputStream`, then read them back with `DataInputStream`. How many bytes does the file have, and why? What happens if you read them back in a different order?

## Q9: `ByteBuffer` and `FileChannel`
*Builds on Q8.*
Put a `long` and an `int` into a `ByteBuffer`, then write it to a file through a `FileChannel`. Read it back into a new buffer. Explain `capacity`, `limit` and `position`, and what `flip()` and `clear()` do.

## Q10: Putting it together: a CSV report
*Builds on Q3 and Q4.*
Given a `transactions.csv` file (`date,account,amount`), with a header and one malformed line:
- total the amount per account, skipping bad lines with a warning
- write `report.csv` sorted by account
- print the report
