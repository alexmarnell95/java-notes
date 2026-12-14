# Trie: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What a trie is | Very easy | [trees](../../tree/notes/README.md) |
| 2 | Insert and contains | Easy | Q1 |
| 3 | Prefix search and autocomplete | Medium | Q2 |
| 4 | Any characters, prefix counts and delete | Medium | Q3 |
| 5 | Autocomplete ranked by popularity | Medium | Q4 |

---

## Q1: What a trie is
What's a trie (prefix tree)? Draw one containing `car`, `cart`, `cat` and `dog`. What do `insert`, `contains` and `startsWith` cost? Why would you use one instead of a `HashSet<String>`?

## Q2: Insert and contains
*Builds on Q1.*
Implement a trie for lowercase `a`–`z` words. Each node has a `Node[26]` array of children and an `isWord` flag. Why do you need the `isWord` flag?

## Q3: Prefix search and autocomplete
*Builds on Q2.*
Add `startsWith(prefix)` and `wordsWithPrefix(prefix)`, which returns every stored word starting with the prefix, in alphabetical order.

## Q4: Any characters, prefix counts and delete
*Builds on Q3.*
Switch the children to a `Map<Character, Node>` so any characters work. Keep a count in each node so that `countWithPrefix(prefix)` is O(length of prefix). Add `delete(word)`, which also removes nodes that are no longer needed.

## Q5: Autocomplete ranked by popularity
*Builds on Q4.*
Store a search count for each word. `suggest(prefix, 3)` returns the 3 most-searched words with that prefix.
