# ANALYSIS.md

## Task 2 — ConcurrentModificationException

### 1. Exact cause

`ConcurrentModificationException` is raised by Java's fail-fast collection iterators when a collection is structurally modified after the iterator is created, except through the iterator's own safe removal method. For `ArrayList`, the iterator compares the list's `modCount` with its own `expectedModCount`. If another operation adds or removes an element while iteration is in progress, the values no longer match and the iterator throws `ConcurrentModificationException`.

This can happen in the same thread, not only between multiple threads. Peak load makes it more likely if the same mutable list is shared across request-processing code.

### 2. Most likely code pattern at line 142

The most likely pattern is removing from the same `ArrayList` inside an enhanced `for` loop:

```java
for (Transaction transaction : transactions) {
    if (shouldRemove(transaction)) {
        transactions.remove(transaction);
    }
}
```

A similar failure can occur if the loop calls another method that adds to or removes from `transactions` while the enhanced `for` loop is still iterating.

### 3. Minimal safe code change

For Java 8 or above, replace the manual loop/removal with `removeIf` using the same condition:

```java
transactions.removeIf(transaction -> shouldRemove(transaction));
```

If extra processing must remain inside the loop, use an explicit iterator and remove through the iterator, not through the list:

```java
Iterator<Transaction> iterator = transactions.iterator();
while (iterator.hasNext()) {
    Transaction transaction = iterator.next();
    if (shouldRemove(transaction)) {
        iterator.remove();
    }
}
```
