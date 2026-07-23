# Java 21 — Pattern Matching for switch (JEP 441)

A comprehensive, hands-on module demonstrating **Pattern Matching for switch** introduced as a final feature in Java 21 (JEP 441), covering type patterns, guarded patterns, null handling, sealed class exhaustiveness, and record deconstruction.

---

## Table of Contents

1. [What Is Pattern Matching for switch?](#1-what-is-pattern-matching-for-switch)
2. [Before vs After Java 21](#2-before-vs-after-java-21)
3. [Pattern Types](#3-pattern-types)
   - [Type Patterns](#31-type-patterns)
   - [Guarded Patterns (when)](#32-guarded-patterns-when)
   - [Null Handling (case null)](#33-null-handling-case-null)
   - [Record Patterns (deconstruction)](#34-record-patterns-deconstruction)
4. [Sealed Classes & Exhaustiveness](#4-sealed-classes--exhaustiveness)
5. [Control Flow Diagram](#5-control-flow-diagram)
6. [Module Structure](#6-module-structure)
7. [Running the Demos](#7-running-the-demos)
8. [Example Walkthrough](#8-example-walkthrough)
9. [Key Rules & Gotchas](#9-key-rules--gotchas)

---

## 1. What Is Pattern Matching for switch?

Java 21 makes `switch` a **powerful control flow expression** that can:

- **Match by type**: `case String s -> ...` (no manual `instanceof` + cast)
- **Add conditions**: `case String s when s.length() > 5 -> ...`
- **Handle null safely**: `case null -> ...` (no more `NullPointerException`)
- **Deconstruct records**: `case Point(int x, int y) -> ...`
- **Enforce exhaustiveness**: when used with sealed classes, the compiler verifies all cases are covered — no `default` needed

This is part of [JEP 441](https://openjdk.org/jeps/441), evolving pattern matching (previewed in Java 16–20) to a final feature.

---

## 2. Before vs After Java 21

![Switch Evolution — Before vs After](src/main/resources/diagrams/switch-evolution.svg)

### The Problem

```java
// BEFORE Java 21 — verbose, error-prone
static String classify(Object obj) {
    if (obj instanceof String) {
        String s = (String) obj;       // manual cast
        return "String: " + s;
    } else if (obj instanceof Integer) {
        Integer i = (Integer) obj;     // manual cast
        return "Integer: " + i;
    }
    return "Unknown";
}
```

### The Solution

```java
// AFTER Java 21 — concise, safe, exhaustive
static String classify(Object obj) {
    return switch (obj) {
        case null      -> "null";
        case String s  -> "String: " + s;
        case Integer i -> "Integer: " + i;
        default        -> "Unknown";
    };
}
```

---

## 3. Pattern Types

### 3.1 Type Patterns

Bind a variable to a type directly in the case label:

```java
return switch (obj) {
    case String s  -> "String of length " + s.length();
    case Integer i -> "Integer: " + i;
    case Double d  -> "Double: " + d;
    case Shape s   -> "Shape: " + s.getClass().getSimpleName();
    default        -> "Unknown";
};
```

- The pattern variable (`s`, `i`, `d`) is automatically in scope within the case body
- No manual `instanceof` check or cast required
- Works with **any reference type** (not just primitives, String, enums)

---

### 3.2 Guarded Patterns (`when`)

Add runtime boolean conditions to pattern cases:

```java
return switch (n) {
    case Integer i when i < 0    -> "negative";
    case Integer i when i == 0   -> "zero";
    case Integer i when i <= 10  -> "small positive";
    case Integer i               -> "large positive";
};
```

**Rules:**
- `when` clause is evaluated **after** the type pattern matches
- Patterns are checked **in declaration order** (top to bottom)
- More specific `when` conditions must come before more general ones

---

### 3.3 Null Handling (`case null`)

```java
return switch (s) {
    case null  -> "got null safely!";
    case String t when t.isEmpty() -> "empty string";
    case String t -> "string: " + t;
};
```

**Before Java 21:** `switch(null)` throws `NullPointerException`
**After Java 21:** `case null` handles null explicitly and safely

---

### 3.4 Record Patterns (Deconstruction)

Deconstruct record components directly in the pattern:

```java
record Point(int x, int y) {}
record Line(Point start, Point end) {}

return switch (line) {
    // Nested deconstruction — extract start.x, start.y, end.x, end.y
    case Line(Point(int x1, int y1), Point(int x2, int y2)) when x1 == x2
        -> "vertical line at x=" + x1;
    case Line(Point(int x1, int y1), Point(int x2, int y2))
        -> "diagonal from (" + x1 + "," + y1 + ") to (" + x2 + "," + y2 + ")";
};
```

**Key points:**
- Works with any record type
- Supports arbitrary nesting depth
- Components can use type patterns (`Point(int x, int y)`) or type-only patterns (`Point p`)
- Combine with `when` guards for additional conditions

---

## 4. Sealed Classes & Exhaustiveness

![Sealed Classes + Pattern Matching](src/main/resources/diagrams/sealed-patterns.svg)

When a `switch` expression matches on a **sealed class**, the compiler verifies that all permitted subtypes are covered:

```java
sealed interface Shape permits Circle, Rectangle, Triangle {}
record Circle(double radius) implements Shape {}
record Rectangle(double w, double h) implements Shape {}
record Triangle(double base, double h) implements Shape {}

// No default needed — compiler knows all cases are covered
double area = switch (shape) {
    case Circle c    -> Math.PI * c.radius() * c.radius();
    case Rectangle r -> r.width() * r.height();
    case Triangle t  -> 0.5 * t.base() * t.height();
};
```

If you add a new `permits` to the sealed interface, the compiler will produce an error on any switch that doesn't handle it — **compile-time safety**.

---

## 5. Control Flow Diagram

![Pattern Matching Control Flow](src/main/resources/diagrams/pattern-flow.svg)

The switch evaluates cases **top to bottom**:
1. First, the type pattern is tested (is the value an instance of this type?)
2. Then, the `when` guard is evaluated (is the boolean condition true?)
3. If both pass, the case body executes
4. If not, the next case is tried
5. If no case matches, `default` handles it (or compile error if sealed exhaustiveness)

---

## 6. Module Structure

```
pattern-matching-switch/
├── pom.xml
└── src/main/java/
    ├── module-info.java
    └── org/abhi/pattern/switchpm/
        ├── SwitchPatternDemo.java          ← Type patterns, null, expression switch
        ├── GuardedPatternsDemo.java        ← when guards, null handling, ordering
        ├── sealed/
        │   └── SealedClassPatternsDemo.java ← Exhaustiveness, sealed hierarchies
        └── record/
            └── RecordPatternsDemo.java      ← Deconstruction, nested patterns

src/main/resources/diagrams/
    ├── switch-evolution.svg                ← Before vs After Java 21
    ├── pattern-flow.svg                    ← Control flow & pattern types
    └── sealed-patterns.svg                 ← Sealed classes + deconstruction
```

---

## 7. Running the Demos

### Prerequisites

- **Java 21** or later
- **Maven 3.9+** (optional)

### Using Maven

```bash
mvn compile -pl pattern-matching-switch

mvn exec:java -pl pattern-matching-switch -Dexec.mainClass="org.abhi.pattern.switchpm.SwitchPatternDemo"
mvn exec:java -pl pattern-matching-switch -Dexec.mainClass="org.abhi.pattern.switchpm.GuardedPatternsDemo"
mvn exec:java -pl pattern-matching-switch -Dexec.mainClass="org.abhi.pattern.switchpm.sealed.SealedClassPatternsDemo"
mvn exec:java -pl pattern-matching-switch -Dexec.mainClass="org.abhi.pattern.switchpm.record.RecordPatternsDemo"
```

### Using javac Directly

```bash
javac -d out \
  src/main/java/module-info.java \
  src/main/java/org/abhi/pattern/switchpm/*.java \
  src/main/java/org/abhi/pattern/switchpm/sealed/*.java \
  src/main/java/org/abhi/pattern/switchpm/record/*.java

java --module-path out -m org.abhi.pattern.switchpm/org.abhi.pattern.switchpm.SwitchPatternDemo
java --module-path out -m org.abhi.pattern.switchpm/org.abhi.pattern.switchpm.GuardedPatternsDemo
java --module-path out -m org.abhi.pattern.switchpm/org.abhi.pattern.switchpm.sealed.SealedClassPatternsDemo
java --module-path out -m org.abhi.pattern.switchpm/org.abhi.pattern.switchpm.record.RecordPatternsDemo
```

---

## 8. Example Walkthrough

### SealedClassPatternsDemo Output (excerpt)

```
======================================================================
  JAVA 21 PATTERN MATCHING - SEALED CLASSES
======================================================================

--- 1. Exhaustive Switch - No Default Needed ---
  describe(Circle) -> Circle with radius 5.0
  describe(Rectangle) -> Rectangle 4.0x6.0
  describe(Triangle) -> Triangle with base 3.0 and height 8.0
  (Compiler verifies all sealed permits are covered)

--- 4. Expression Evaluator - Recursive Sealed Patterns ---
  eval(2 + 3)           = 5.0
  eval((2 + 3) * 4)     = 20.0
  eval(-5)              = -5.0
  eval(-2 * (3 + 4))    = -14.0
```

### RecordPatternsDemo Output (excerpt)

```
--- 2. Nested Deconstruction ---
  analyze(Line[start=Point[x=0, y=0], end=Point[x=5, y=5]]) -> diagonal from (0,0) to (5,5)
  analyze(Line[start=Point[x=1, y=0], end=Point[x=1, y=10]]) -> vertical line at x=1 (length 10)
  analyze(Line[start=Point[x=0, y=3], end=Point[x=7, y=3]]) -> horizontal line at y=3 (length 7)

--- 4. Real-World: Person + Address Processing ---
  evaluate(Alice) -> Alice: Springfield resident
  evaluate(Bob) -> Bob: minor (age 17)
```

---

## 9. Key Rules & Gotchas

| Rule | Description |
|---|---|
| **Dominance** | More specific patterns must come before general ones (`Integer` before `Number`) |
| **Ordering** | `when` guards are evaluated top-to-bottom; first match wins |
| **Scoping** | Pattern variables are only in scope within their case body |
| **Exhaustiveness** | Sealed classes don't require `default`; the compiler checks |
| **Null safety** | `case null` must come before type patterns (type patterns don't match null) |
| **No primitive patterns** | `case int i` is a preview feature — use `case Integer i` in Java 21 |
| **No multiple patterns** | `case A \| B` (pipe) is a preview feature — use separate cases in Java 21 |
| **Record patterns** | Destructure only `record` types (not regular classes) |

---

## References

- [JEP 441: Pattern Matching for switch](https://openjdk.org/jeps/441)
- [JEP 441 Status: Final](https://openjdk.org/jeps/441)
- [Java SE 21 Language Specification — Switch Expressions](https://docs.oracle.com/javase/specs/jls/se21/html/jls-15.html#jls-15.28)
