# Generics

> Type parameters, bounded types, wildcards (PECS), type erasure.

## Key points
#### Generic Lists: List<T>
- If you want to operate of a collection of a generic type, eg List<T>, you must remember PECS: producers extend, consumers super. Because Lists are invariant at runtime, you need to add something for the compiler to understands what to do. 
- By using `List<? extends V>` we are saying "a list of some subtype of V". This could look like `List<? extends Number>` which would allow us to read a `List<Integer>`. However we **cannot** add to the list like this
- To add to the list, we create a function that takes a `List<? super V>` or "A list of V or some super type of it". Eg we could says List<Integer> but add a Number object to it.
- These together protect the Lists from having unsupported types added or read from them 



## Gotchas
- 

## See also
- Examples: [`../examples/`](../examples/)
- Questions: [`../questions/README.md`](../questions/README.md)
