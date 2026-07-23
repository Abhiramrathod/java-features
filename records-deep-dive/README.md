# Java 21 — Records Deep Dive (JEP 395)

A comprehensive module explaining **Java Records** — why they were introduced, how to use every feature, real-world patterns, and when to choose records vs classes vs enums.

---

## Table of Contents

1. [Why Records Were Introduced](#1-why-records-were-introduced)
2. [The Problem: Boilerplate Hell](#2-the-problem-boilerplate-hell)
3. [Record Syntax & Anatomy](#3-record-syntax--anatomy)
4. [Auto-Generated Methods](#4-auto-generated-methods)
5. [Advanced Features](#5-advanced-features)
   - [Compact Constructor](#51-compact-constructor-validation)
   - [Canonical Constructor](#52-canonical-constructor-full-control)
   - [Custom Methods](#53-custom-instance-methods)
   - [Static Members](#54-static-fields--factory-methods)
   - [Generic Records](#55-generic-records)
   - [Custom equals/hashCode](#56-custom-equals--hashcode)
   - [Records + Sealed Interfaces](#57-records--sealed-interfaces)
6. [Real-World Use Cases](#6-real-world-use-cases)
7. [Record vs Class vs Enum](#7-record-vs-class-vs-enum)
8. [Pros & Cons](#8-pros--cons)
9. [Framework Compatibility](#9-framework-compatibility)
10. [Module Structure](#10-module-structure)
11. [Running the Demos](#11-running-the-demos)
12. [References](#12-references)

---

## 1. Why Records Were Introduced

![Record vs Class Anatomy](src/main/resources/diagrams/record-vs-class.svg)

Before Java 16, creating a simple data carrier (DTO/POJO) required **50-100 lines** of boilerplate:

- Private final fields
- Constructor
- Getter methods
- `equals()` — manual, error-prone
- `hashCode()` — must be consistent with equals
- `toString()` — manual formatting

**Records (JEP 395)** solve this by letting you declare a data carrier in **one line**, with the compiler generating all the boilerplate correctly.

---

## 2. The Problem: Boilerplate Hell

### Before Records (Traditional POJO)

```java
// ~50 lines for a simple 2-field data class
public class Point {
    private final int x;
    private final int y;

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int x() { return x; }
    public int y() { return y; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point other)) return false;
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "Point[x=" + x + ", y=" + y + "]";
    }
}
```

### After Records

```java
// 1 line — everything above is auto-generated
public record Point(int x, int y) {}
```

---

## 3. Record Syntax & Anatomy

![Record Features & Use Cases](src/main/resources/diagrams/record-features.svg)

### Basic Declaration

```java
// Record components (state description)
public record Point(int x, int y) {}
public record Person(String name, int age) {}
public record Color(int r, int g, int b) {}
```

### What the Compiler Generates

| Member | Generated? | Description |
|---|---|---|
| `private final` fields | Yes | One per component, in declaration order |
| Canonical constructor | Yes | `Point(int x, int y)` — assigns all fields |
| Accessor methods | Yes | `x()`, `y()` (not `getX()`) |
| `equals(Object)` | Yes | Value-based equality using all components |
| `hashCode()` | Yes | Consistent with equals, using all components |
| `toString()` | Yes | `Point[x=3, y=4]` format |
| No-arg constructor | **No** | Records have no default constructor |
| Setters | **No** | Records are immutable |

### Key Differences from Classes

| Feature | Record | Class |
|---|---|---|
| Immutability | Enforced (final fields) | Manual |
| Extends class | No (implicitly final) | Yes |
| Implements interfaces | Yes | Yes |
| Instance fields | Only record components | Any |
| No-arg constructor | No (unless compact) | Yes (if no other ctor) |
| `name()` vs `getName()` | `name()` convention | `getName()` convention |

---

## 4. Auto-Generated Methods

### Constructor

```java
Person alice = new Person("Alice", 30);  // canonical constructor
```

### Accessors

```java
alice.name()   // "Alice"  — NOT getName()
alice.age()    // 30       — NOT getAge()
```

### toString()

```java
alice.toString()  // "Person[name=Alice, age=30]"
```

### equals() & hashCode()

```java
Person alice2 = new Person("Alice", 30);
alice.equals(alice2)    // true  (value-based)
alice == alice2          // false (different references)
alice.hashCode() == alice2.hashCode()  // true (contract satisfied)
```

---

## 5. Advanced Features

### 5.1 Compact Constructor (Validation)

The compact constructor has **no parameter list** — it runs before field assignment and is ideal for validation:

```java
public record PositiveInt(int value) {
    // Compact constructor — no params, just validation
    public PositiveInt {
        if (value < 0) {
            throw new IllegalArgumentException("Must be non-negative: " + value);
        }
    }
}
```

### 5.2 Canonical Constructor (Full Control)

The canonical constructor has the full parameter list and must assign all fields:

```java
public record Email(String local, String domain) {
    public Email(String local, String domain) {
        Objects.requireNonNull(local, "local must not be null");
        this.local = local.toLowerCase();     // normalize on construction
        this.domain = domain.toLowerCase();
    }
}
```

### 5.3 Custom Instance Methods

Records can have any number of custom methods:

```java
public record Temperature(double celsius) {
    public double fahrenheit() { return celsius * 9.0 / 5.0 + 32; }
    public double kelvin()     { return celsius + 273.15; }
    public boolean isFreezing() { return celsius <= 0; }
}
```

### 5.4 Static Fields & Factory Methods

```java
public record Money(double amount, String currency) {
    public static final Money ZERO_USD = new Money(0, "USD");

    public static Money usd(double amount) {
        return new Money(amount, "USD");
    }
}
```

### 5.5 Generic Records

```java
public record Pair<A, B>(A first, B second) {
    public <C> Pair<A, C> mapSecond(Function<B, C> fn) {
        return new Pair<>(first, fn.apply(second));
    }
}
```

### 5.6 Custom equals() / hashCode()

Override when default behavior isn't sufficient:

```java
public record Coordinate(double lat, double lon) {
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Coordinate other)) return false;
        return Math.abs(lat - other.lat) < 0.0001
            && Math.abs(lon - other.lon) < 0.0001;
    }
}
```

### 5.7 Records + Sealed Interfaces

Records are a natural fit for sealed hierarchies:

```java
sealed interface JsonValue permits JsonString, JsonNumber, JsonBool {}
record JsonString(String value) implements JsonValue {}
record JsonNumber(double value) implements JsonValue {}
record JsonBool(boolean value) implements JsonValue {}
```

---

## 6. Real-World Use Cases

| Use Case | Example | Why Record? |
|---|---|---|
| **API DTO** | `record User(String name, int age)` | Auto JSON, immutability |
| **Value Object** | `record Money(double amount, String currency)` | Equality, validation |
| **Tuple/Pair** | `record Pair<A,B>(A first, B second)` | Multiple return values |
| **Configuration** | `record Config(String host, int port)` | Immutable settings |
| **Cache Entry** | `record CacheEntry<T>(T value, long expiry)` | TTL, immutability |
| **Stream Result** | `record Statistics(double min, double max, double avg)` | Return multiple values |
| **Tree Node** | `record TreeNode<T>(T value, List<TreeNode<T>> children)` | Recursive data |
| **Sealed Hierarchy** | `sealed interface Expr permits Add, Mul, Neg` | Pattern matching |

---

## 7. Record vs Class vs Enum

### When to Use What

| Use Record | Use Class | Use Enum |
|---|---|---|
| Data carrier / DTO | Mutable state | Fixed constants |
| Immutable value object | Complex behavior | State machines |
| Map/Set key | Singleton pattern | Strategy pattern |
| Stream intermediary | Inheritance hierarchy | Singleton per constant |
| API response | Thread management | Configuration options |

### Comparison Table

| Feature | Record | Class | Enum |
|---|---|---|---|
| Mutability | Immutable | Mutable/Immutable | Immutable |
| Fields | Components only | Any | Constants |
| Constructor | Auto (canonical) | Manual | Implicit |
| equals/hashCode | Auto (value) | Manual | Identity |
| Extends class | No | Yes | No (extends Enum) |
| Implements interface | Yes | Yes | Yes |
| Pattern matching | Destructure | Type check only | Type check only |
| Serialization | Built-in | Manual | Built-in |

---

## 8. Pros & Cons

![Pros & Cons](src/main/resources/diagrams/pros-cons.svg)

### Pros

1. **Minimal boilerplate** — 50 lines → 1 line
2. **Always-correct methods** — compiler-generated equals/hashCode/toString
3. **Immutable by design** — thread-safe, no defensive copies
4. **Pattern matching ready** — destructure in switch expressions
5. **Perfect Map/Set keys** — value-based equality
6. **Serializable** — built-in serialization support
7. **Sealed hierarchies** — exhaustiveness checking in switch

### Cons

1. **Immutable only** — no setters, no mutable fields
2. **Cannot extend classes** — implicitly final (can only implement interfaces)
3. **No no-arg constructor** — cannot create `new Point()` without args
4. **Learning curve** — `name()` not `getName()`, different from JavaBean convention
5. **Framework compatibility** — some frameworks expect JavaBeans (get/set)
6. **Not for entities** — JPA entities still need mutable classes
7. **Cannot customize serialization** — limited control over `readObject`/`writeObject`

---

## 9. Framework Compatibility

| Framework | Support | Notes |
|---|---|---|
| **Jackson** | 2.12+ | Automatic record deserialization |
| **Spring Boot** | 3.x+ | `@RequestBody`, `@ConfigurationProperties` |
| **Gson** | Manual | Needs `RecordTypeAdapter` |
| **JUnit** | Full | Perfect for test data |
| **JPA/Hibernate** | 6.2+ | Embeddables only, not entities |
| **Lombok** | Not needed | Records replace `@Data`/`@Value` |
| **MapStruct** | Full | Component mapping works |
| **Protobuf** | 3.21+ | Record support for proto messages |

---

## 10. Module Structure

```
records-deep-dive/
├── pom.xml
├── README.md
└── src/main/java/
    ├── module-info.java
    └── org/abhi/records/
        ├── RecordBasicsDemo.java        ← Why introduced, syntax, auto-generated methods
        ├── RecordAdvancedDemo.java      ← Compact ctors, generics, custom equals, sealed
        ├── RecordUseCasesDemo.java      ← Real-world: DTO, Builder, Cache, Tree, Pair
        └── RecordComparisonDemo.java    ← Record vs Class vs Enum, pros/cons

src/main/resources/diagrams/
    ├── record-vs-class.svg             ← Anatomy comparison, boilerplate elimination
    ├── record-features.svg             ← Features, use cases, advanced features
    └── pros-cons.svg                   ← Pros, cons, when-to-use, framework compat
```

---

## 11. Running the Demos

### Prerequisites

- **Java 16+** (records are final since Java 16, available in Java 21)

### Using Maven

```bash
mvn compile -pl records-deep-dive

mvn exec:java -pl records-deep-dive -Dexec.mainClass="org.abhi.records.RecordBasicsDemo"
mvn exec:java -pl records-deep-dive -Dexec.mainClass="org.abhi.records.RecordAdvancedDemo"
mvn exec:java -pl records-deep-dive -Dexec.mainClass="org.abhi.records.RecordUseCasesDemo"
mvn exec:java -pl records-deep-dive -Dexec.mainClass="org.abhi.records.RecordComparisonDemo"
```

### Using javac Directly

```bash
javac -d out \
  src/main/java/module-info.java \
  src/main/java/org/abhi/records/*.java

java --module-path out -m org.abhi.records/org.abhi.records.RecordBasicsDemo
java --module-path out -m org.abhi.records/org.abhi.records.RecordAdvancedDemo
java --module-path out -m org.abhi.records/org.abhi.records.RecordUseCasesDemo
java --module-path out -m org.abhi.records/org.abhi.records.RecordComparisonDemo
```

---

## 12. References

- [JEP 395: Records and Sealed Classes](https://openjdk.org/jeps/395)
- [Java SE 21 Language Specification — Records](https://docs.oracle.com/javase/specs/jls/se21/html/jls-8.html#jls-8.10)
- [Records Tutorial (Oracle)](https://docs.oracle.com/javase/tutorial/java/records/)
