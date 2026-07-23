# Java 21 — Sequenced Collections (JEP 431)

A comprehensive, hands-on module demonstrating the **SequencedCollection** API introduced in Java 21 (JEP 431), covering all three interfaces (`SequencedCollection`, `SequencedSet`, `SequencedMap`) with detailed examples and visual diagrams.

---

## Table of Contents

1. [What Are Sequenced Collections?](#1-what-are-sequenced-collections)
2. [The Problem Before Java 21](#2-the-problem-before-java-21)
3. [Type Hierarchy](#3-type-hierarchy)
4. [The Three Interfaces](#4-the-three-interfaces)
   - [SequencedCollection\<E\>](#41-sequencedcollectione)
   - [SequencedSet\<E\>](#42-sequencedsete)
   - [SequencedMap\<K,V\>](#43-sequencedmapkv)
5. [Operations — Before vs After](#5-operations--before-vs-after)
6. [The reversed() View — Deep Dive](#6-the-reversed-view--deep-dive)
7. [Module Structure](#7-module-structure)
8. [Running the Demos](#8-running-the-demos)
9. [Example Walkthrough](#9-example-walkthrough)
10. [Key Takeaways](#10-key-takeaways)

---

## 1. What Are Sequenced Collections?

Java 21 introduces **Sequenced Collections** — a new family of interfaces that represent collections with a well-defined **encounter order** (the order in which elements are inserted). These interfaces provide a **uniform API** to access, insert, and remove elements at both ends of a collection, as well as obtain a **reverse-ordered view**.

This is part of [JEP 431](https://openjdk.org/jeps/431), addressing a long-standing inconsistency in the Java Collections Framework where different collection types had different methods for the same logical operations.

---

## 2. The Problem Before Java 21

Before Java 21, accessing the first/last element of a collection depended entirely on which implementation you used:

| Operation | LinkedList | ArrayList | ArrayDeque |
|---|---|---|---|
| Get first | `getFirst()` | `get(0)` | `getFirst()` |
| Get last | `getLast()` | `get(size()-1)` | `getLast()` |
| Add first | `addFirst(e)` | `add(0, e)` | `addFirst(e)` |
| Add last | `addLast(e)` | `add(e)` | `addLast(e)` |
| Remove first | `removeFirst()` | `remove(0)` | `removeFirst()` |
| Remove last | `removeLast()` | `remove(size()-1)` | `removeLast()` |

This inconsistency meant you had to know the **concrete type** to perform end-access operations, breaking polymorphism and making code brittle.

---

## 3. Type Hierarchy

![SequencedCollection Type Hierarchy](src/main/resources/diagrams/class-hierarchy.svg)

### Key Points

- **`SequencedCollection<E>`** extends `Collection<E>` — adds methods for accessing both ends.
- **`SequencedSet<E>`** extends both `SequencedCollection<E>` and `Set<E>` — combines sequenced access with set semantics (no duplicates).
- **`SequencedMap<K,V>`** extends `Map<K,V>` — adds methods for accessing both ends of an ordered map.
- All three interfaces include a `reversed()` method that returns a lazy, bidirectional reverse-ordered view.

### Supported Implementations

| Interface | Implementations |
|---|---|
| `SequencedCollection` | `ArrayList`, `LinkedList`, `ArrayDeque`, `LinkedHashSet`, `LinkedHashMap.values()` |
| `SequencedSet` | `LinkedHashSet`, `TreeSet` (natural ordering), `EnumSet` |
| `SequencedMap` | `LinkedHashMap`, `TreeMap` (natural ordering), `EnumMap` |

> **Note:** `TreeSet` and `TreeMap` implement `SequencedSet`/`SequencedMap` because their natural ordering provides a deterministic encounter order. However, plain `HashSet` and `HashMap` do **not** implement these interfaces.

---

## 4. The Three Interfaces

### 4.1 SequencedCollection\<E\>

The core interface that adds sequenced-access methods to any `Collection`.

```java
public interface SequencedCollection<E> extends Collection<E> {

    // Retrieval (no removal)
    E getFirst();
    E getLast();

    // Insertion at ends
    void addFirst(E e);
    void addLast(E e);

    // Removal from ends
    E removeFirst();
    E removeLast();

    // Reverse-ordered view
    SequencedCollection<E> reversed();
}
```

**Example:**
```java
SequencedCollection<String> list = new ArrayList<>(List.of("A", "B", "C"));

list.getFirst();        // "A"
list.getLast();         // "C"
list.addFirst("Z");     // list = [Z, A, B, C]
list.addLast("D");      // list = [Z, A, B, C, D]
list.removeFirst();     // returns "Z", list = [A, B, C, D]
list.removeLast();      // returns "D", list = [A, B, C]
list.reversed();        // [C, B, A]
```

---

### 4.2 SequencedSet\<E\>

Extends both `SequencedCollection<E>` and `Set<E>`. The key difference: `reversed()` returns a `SequencedSet` (not just a `SequencedCollection`).

```java
public interface SequencedSet<E> extends SequencedCollection<E>, Set<E> {
    SequencedSet<E> reversed();
}
```

**Example:**
```java
SequencedSet<String> colors = new LinkedHashSet<>(List.of("Red", "Green", "Blue"));

colors.getFirst();       // "Red"
colors.getLast();        // "Blue"
colors.addFirst("Yellow");  // [Yellow, Red, Green, Blue]
colors.reversed();       // [Blue, Green, Red, Yellow]  — returns SequencedSet
```

---

### 4.3 SequencedMap\<K,V\>

Extends `Map<K,V>` with sequenced-access methods for key-value pairs.

```java
public interface SequencedMap<K,V> extends Map<K,V> {

    // Retrieval
    Map.Entry<K,V> firstEntry();
    Map.Entry<K,V> lastEntry();

    // Insertion at ends
    void putFirst(K k, V v);
    void putLast(K k, V v);

    // Removal from ends
    Map.Entry<K,V> pollFirstEntry();
    Map.Entry<K,V> pollLastEntry();

    // Sequenced sub-views (override Map's methods with covariant return types)
    SequencedSet<K> sequencedKeySet();
    SequencedCollection<V> sequencedValues();
    SequencedSet<Map.Entry<K,V>> sequencedEntrySet();

    // Reverse-ordered view
    SequencedMap<K,V> reversed();
}
```

**Example:**
```java
SequencedMap<String, Integer> scores = new LinkedHashMap<>();
scores.put("Alice", 95);
scores.put("Bob", 87);

scores.firstEntry();        // Alice=95
scores.lastEntry();         // Bob=87
scores.putFirst("Zara", 100);  // {Zara=100, Alice=95, Bob=87}
scores.putLast("Eve", 92);     // {Zara=100, Alice=95, Bob=87, Eve=92}
scores.pollFirstEntry();    // returns Zara=100, removes it
scores.reversed();          // {Eve=92, Bob=87, Alice=95}

// Sequenced sub-views
scores.sequencedKeySet();   // SequencedSet: [Alice, Bob]
scores.sequencedValues();   // SequencedCollection: [95, 87]
scores.sequencedEntrySet(); // SequencedSet of entries
```

---

## 5. Operations — Before vs After

![Operations Comparison](src/main/resources/diagrams/operations-comparison.svg)

### Unified Code Example

**Before Java 21** — you needed type-specific code:
```java
// Different code for different types!
if (collection instanceof LinkedList<?> ll) {
    return ll.getFirst();
} else if (collection instanceof ArrayDeque<?> dq) {
    return dq.getFirst();
} else if (collection instanceof ArrayList<?> al) {
    return al.get(0);
}
```

**After Java 21** — one uniform call:
```java
// Works with ANY SequencedCollection implementation
SequencedCollection<?> sc = collection;
return sc.getFirst();
```

---

## 6. The reversed() View — Deep Dive

![reversed() View Mechanism](src/main/resources/diagrams/reversed-view.svg)

### How It Works

`reversed()` returns a **lazy view** — not a copy. The view and the original collection share the same underlying data. Mutations on one are immediately visible on the other.

```java
SequencedCollection<String> original = new ArrayList<>(List.of("A", "B", "C"));
SequencedCollection<String> reversed = original.reversed();

System.out.println(original);  // [A, B, C]
System.out.println(reversed);  // [C, B, A]

// Adding to the original affects the view
original.add("D");
System.out.println(reversed);  // [D, C, B, A]

// Adding through the view affects the original
reversed.addFirst("X");  // adds "X" at first of reversed = last of original
System.out.println(original);  // [A, B, C, D, X]
```

### Key Properties

| Property | Description |
|---|---|
| **Not a copy** | `reversed()` does not create a new data structure |
| **Bidirectional** | Mutations propagate both ways |
| **Identity** | `reversed().reversed() == original` (same object reference) |
| **Type-preserving** | `SequencedSet.reversed()` returns `SequencedSet`, `SequencedMap.reversed()` returns `SequencedMap` |

### Operation Mapping

| Original Operation | Reversed View Operation |
|---|---|
| `original.addFirst(e)` | `reversed.addLast(e)` |
| `original.addLast(e)` | `reversed.addFirst(e)` |
| `original.removeFirst()` | `reversed.removeLast()` |
| `original.removeLast()` | `reversed.removeFirst()` |
| `original.getFirst()` | `reversed.getLast()` |
| `original.getLast()` | `reversed.getFirst()` |

---

## 7. Module Structure

```
sequenced-collections/
├── pom.xml
└── src/main/java/
    ├── module-info.java
    └── org/abhi/sequenced/
        ├── SequencedCollectionDemo.java   ← Main demo (ArrayList, LinkedList, ArrayDeque)
        ├── SequencedSetDemo.java          ← SequencedSet examples (LinkedHashSet)
        ├── SequencedMapDemo.java          ← SequencedMap examples (LinkedHashMap)
        └── ReversedViewDemo.java          ← Deep dive into reversed() view

src/main/resources/diagrams/
    ├── class-hierarchy.svg                ← Type hierarchy diagram
    ├── operations-comparison.svg          ← Before vs After Java 21
    └── reversed-view.svg                  ← reversed() mechanism
```

---

## 8. Running the Demos

### Prerequisites

- **Java 21** or later
- **Maven 3.9+** (optional — can compile directly with `javac`)

### Using Maven

```bash
# From the project root
mvn compile -pl sequenced-collections

# Run individual demos
mvn exec:java -pl sequenced-collections -Dexec.mainClass="org.abhi.sequenced.SequencedCollectionDemo"
mvn exec:java -pl sequenced-collections -Dexec.mainClass="org.abhi.sequenced.SequencedSetDemo"
mvn exec:java -pl sequenced-collections -Dexec.mainClass="org.abhi.sequenced.SequencedMapDemo"
mvn exec:java -pl sequenced-collections -Dexec.mainClass="org.abhi.sequenced.ReversedViewDemo"
```

### Using javac Directly

```bash
# From the sequenced-collections directory
javac -d out --module-source-path src/main/java src/main/java/module-info.java src/main/java/org/abhi/sequenced/*.java

# Run
java --module-path out -m org.abhi.sequenced/org.abhi.sequenced.SequencedCollectionDemo
java --module-path out -m org.abhi.sequenced/org.abhi.sequenced.SequencedSetDemo
java --module-path out -m org.abhi.sequenced/org.abhi.sequenced.SequencedMapDemo
java --module-path out -m org.abhi.sequenced/org.abhi.sequenced.ReversedViewDemo
```

---

## 9. Example Walkthrough

### SequencedCollectionDemo Output (excerpt)

```
======================================================================
  JAVA 21 SEQUENCED COLLECTION — COMPREHENSIVE DEMO
======================================================================

--- 1. ArrayList as SequencedCollection ---
  Collection : [Alice, Bob, Charlie, Diana]
  getFirst() : Alice
  getLast()  : Diana
  reversed() : [Diana, Charlie, Bob, Alice]

  After addFirst("Zara") and addLast("Eve"):
  Collection : [Zara, Alice, Bob, Charlie, Diana, Eve]

  removeFirst() → Zara
  removeLast()  → Eve
  Collection    : [Alice, Bob, Charlie, Diana]

--- 4. reversed() — Lazy Reverse View ---
  Original  : [A, B, C, D, E]
  Reversed  : [E, D, C, B, A]

  After adding 'F' to original:
  Original  : [A, B, C, D, E, F]
  Reversed  : [F, E, D, C, B, A]
```

### SequencedSetDemo Output (excerpt)

```
--- 3. reversed() Returns SequencedSet ---
  Original  (SequencedSet) : [1, 2, 3, 4, 5]
  Reversed  (SequencedSet) : [5, 4, 3, 2, 1]
  Reversed type: ReverseLinkedHashSetView

  reversed().reversed() == original? true
  reversed().reversed() content: [1, 2, 3, 4, 5]
```

### SequencedMapDemo Output (excerpt)

```
--- 5. reversed() — Lazy Reverse View of Map ---
  Original : {1=First, 2=Second, 3=Third}
  Reversed : {3=Third, 2=Second, 1=First}
  Reversed type: ReversedLinkedHashMapView

  Iterating reversed map:
    3 → Third
    2 → Second
    1 → First

--- 6. Sequenced Key Set & Values ---
  sequencedKeySet() (SequencedSet) : [delta, alpha, charlie, bravo]
  sequencedKeySet().getFirst()     : delta
  sequencedKeySet().reversed()     : [bravo, charlie, alpha, delta]

  sequencedValues() (SequencedCollection): [4, 1, 3, 2]
  sequencedValues().getFirst()           : 4
  sequencedValues().reversed()           : [2, 3, 1, 4]
```

---

## 10. Key Takeaways

1. **Uniform API** — `getFirst()`, `getLast()`, `addFirst()`, `addLast()`, `removeFirst()`, `removeLast()` work identically across `ArrayList`, `LinkedList`, `ArrayDeque`, and any `SequencedCollection`.

2. **`reversed()` is a view** — No data copying. Changes propagate bidirectionally. `reversed().reversed()` returns the original object.

3. **`SequencedSet` and `SequencedMap`** extend the concept to sets and maps, with `reversed()` returning the appropriate sub-interface type.

4. **No more `Stack`** — Use `ArrayDeque` or `ArrayList` with `SequencedCollection` methods for both FIFO and LIFO patterns.

5. **Backward compatible** — Existing code continues to work. These are new interfaces; existing classes now implement them.

---

## References

- [JEP 431: Sequenced Collections](https://openjdk.org/jeps/431)
- [Java SE 21 API: SequencedCollection](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/SequencedCollection.html)
- [Java SE 21 API: SequencedSet](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/SequencedSet.html)
- [Java SE 21 API: SequencedMap](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/SequencedMap.html)
