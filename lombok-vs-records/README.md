# Java 21 — Lombok vs Records Comparison

A comprehensive module comparing **Project Lombok annotations** with **Java Records** — showing what each does, when to use which, and the real scenarios where one wins over the other.

---

## Table of Contents

1. [Overview](#1-overview)
2. [The Problem](#2-the-problem)
3. [Lombok Annotations vs Record Equivalents](#3-lombok-annotations-vs-record-equivalents)
4. [Real Scenario Comparison](#4-real-scenario-comparison)
5. [When Lombok Still Wins](#5-when-lombok-still-wins)
6. [Decision Flowchart](#6-decision-flowchart)
7. [Feature Matrix](#7-feature-matrix)
8. [Migration Guide](#8-migration-guide)
9. [Module Structure](#9-module-structure)
10. [Running the Demos](#10-running-the-demos)
11. [References](#11-references)

---

## 1. Overview

![Annotation Equivalence](src/main/resources/diagrams/annotation-equivalence.svg)

Both Lombok and Records aim to **reduce boilerplate** in Java, but they take different approaches:

| Aspect | Lombok | Records |
|---|---|---|
| **Approach** | Annotation processing (compile-time code generation) | Language feature (JVM-level support) |
| **Mutability** | Configurable (`@Data` = mutable, `@Value` = immutable) | Always immutable |
| **Dependencies** | Requires `lombok.jar` on classpath | Zero dependencies (built into JDK) |
| **Framework** | Annotation processor, IDE plugin needed | Native Java, works everywhere |
| **Immutability** | Manual enforcement | JVM-enforced (final fields, no setters) |

### When to Use What (Quick Summary)

- **Use Records** for DTOs, value objects, Map keys, sealed hierarchies, API responses
- **Use Lombok** for JPA entities, mutable beans, inheritance hierarchies, logging, builders with defaults
- **Use Both** in large projects — records for new DTOs, Lombok for existing entities

---

## 2. The Problem

Before Java 16, creating a simple DTO required either:
1. **50+ lines of manual code** (constructor, getters, setters, equals, hashCode, toString)
2. **Lombok annotations** (`@Data`, `@Value`) to auto-generate the boilerplate

With Java Records, most DTO boilerplate disappears with **a single line of code** — and no external dependency.

### The Evolution

```
Manual POJO (50 lines)
    ↓ Lombok @Data (1 annotation, 50 lines → 5 lines)
    ↓ Java Record (1 line, 0 dependencies)
```

---

## 3. Lombok Annotations vs Record Equivalents

![Annotation Equivalence Detail](src/main/resources/diagrams/annotation-equivalence.svg)

### 3.1 @Data → Record

**Lombok:**
```java
@Data
public class UserDto {
    private String name;
    private String email;
    private int age;
}
```

**Record:**
```java
public record UserDto(String name, String email, int age) {}
```

**Difference:** Record is immutable (no setters), uses `name()` not `getName()`.

### 3.2 @Value → Record

**Lombok:**
```java
@Value
public class Point {
    int x;
    int y;
}
```

**Record:**
```java
public record Point(int x, int y) {}
```

**Verdict:** Identical behavior. Records are the language-level equivalent of `@Value`.

### 3.3 @Getter / @Setter → Record

**Lombok:**
```java
@Getter @Setter
public class Config {
    private String host;
    private int port;
}
```

**Record:**
```java
public record Config(String host, int port) {}
```

**Difference:** Record auto-generates `host()`, `port()` but NO setters. If you need setters, use a class + `@Setter`.

### 3.4 @Builder → Record (Manual Builder)

**Lombok:**
```java
@Builder
public class HttpRequest {
    String method;
    String url;
    int timeout;
}
// Usage: HttpRequest.builder().method("GET").url("/api").build();
```

**Record:**
```java
public record HttpRequest(String method, String url, int timeout) {
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String method = "GET";
        private String url = "";
        private int timeout = 30000;
        public Builder method(String m) { this.method = m; return this; }
        public Builder url(String u) { this.url = u; return this; }
        public Builder timeout(int t) { this.timeout = t; return this; }
        public HttpRequest build() { return new HttpRequest(method, url, timeout); }
    }
}
```

**Verdict:** Lombok wins — `@Builder` is one annotation vs 15+ lines of manual code.

### 3.5 @ToString → Record (Auto-Generated)

**Lombok:**
```java
@ToString(exclude = {"password"})
public class Account {
    String name;
    String password;
}
```

**Record:**
```java
public record Account(String name, String password) {
    @Override
    public String toString() {
        return "Account[name=" + name + ", password=***]";
    }
}
```

**Verdict:** Record wins — auto-generated toString, override only when you need to hide fields.

### 3.6 @EqualsAndHashCode → Record (Auto-Generated)

**Lombok:**
```java
@EqualsAndHashCode(of = {"id"})
public class Entity {
    Long id;
    String name;
}
```

**Record:**
```java
public record Entity(Long id, String name, String transientField) {
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Entity e)) return false;
        return Objects.equals(id, e.id);  // only compare id
    }
    @Override
    public int hashCode() { return Objects.hash(id); }
}
```

**Verdict:** Record wins — auto-generated, override only when you need custom behavior.

### 3.7 @RequiredArgsConstructor → Record (Canonical Constructor)

**Lombok:**
```java
@RequiredArgsConstructor
public class Service {
    private final Repository repo;
    private final Config config;
}
```

**Record:**
```java
public record Service(Repository repo, Config config) {}
```

**Verdict:** Record wins — canonical constructor for ALL components, zero boilerplate.

### 3.8 @NoArgsConstructor → Record (NOT POSSIBLE)

**Lombok:**
```java
@NoArgsConstructor
public class Product {
    String name;
    double price;
}
```

**Record:**
```java
public record Product(String name, double price) {
    // No no-arg constructor possible!
    // Use compact ctor for validation:
    public Product {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative");
    }
    // Factory method as alternative:
    public static Product empty() { return new Product("", 0.0); }
}
```

**Verdict:** Lombok wins — records cannot have no-arg constructors (frameworks like JPA need them).

---

## 4. Real Scenario Comparison

![Decision Flowchart](src/main/resources/diagrams/decision-flowchart.svg)

### Scenario 1: API DTO → Record Wins

```java
// Record: 1 line, zero dependencies
public record UserDto(String name, String email, int age) {}

// Lombok: @Data works but adds dependency for same result
@Data
public class UserDto { String name; String email; int age; }
```

**Why Record wins:** Immutable, auto equals/hashCode, JSON-serializable, zero dependencies.

### Scenario 2: JPA Entity → Lombok Wins

```java
// Record: CANNOT be JPA entity (no no-arg ctor, immutable)
public record JpaUser(Long id, String name) {}  // WRONG!

// Lombok: works perfectly
@Entity
@Getter @Setter @NoArgsConstructor
public class JpaUser {
    @Id Long id;
    String name;
}
```

**Why Lombok wins:** JPA needs no-arg constructor + setters for dirty checking.

### Scenario 3: Builder with Defaults → Lombok Wins

```java
// Record: manual builder (15+ lines)
public record ApiRequest(String url, String method, int timeout) {
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String url = "";
        private String method = "GET";
        private int timeout = 30000;
        // ... 10+ more lines
    }
}

// Lombok: @Builder(defaults=...) handles it automatically
@Builder(defaults = @Builder.Default(timeout = 30000, retries = 3))
public class ApiRequest { String url; String method; int timeout; int retries; }
```

**Why Lombok wins:** `@Builder(defaults=...)` is one annotation vs 15+ lines of manual code.

### Scenario 4: Value Object with Validation → Tie

```java
// Record: compact ctor + factory method
public record Email(String local, String domain) {
    public Email {
        if (local == null || local.isBlank()) throw new IllegalArgumentException("blank local");
        if (domain == null || !domain.contains(".")) throw new IllegalArgumentException("bad domain");
    }
    public static Email of(String local, String domain) {
        return new Email(local.toLowerCase(), domain.toLowerCase());
    }
    public String full() { return local + "@" + domain; }
}

// Lombok: @Value + custom constructor
@Value
public class Email {
    String local;
    String domain;
    public Email(String local, String domain) {
        if (local == null || local.isBlank()) throw new IllegalArgumentException("blank local");
        this.local = local.toLowerCase();
        this.domain = domain.toLowerCase();
    }
    public String full() { return local + "@" + domain; }
}
```

**Verdict:** Tie — both achieve the same result. Record uses compact ctor, Lombok uses custom ctor.

### Scenario 5: Mutable DTO → Lombok Wins

```java
// Record: IMPOSSIBLE — records are immutable
public record MutableProfile(String name, boolean online) {}  // NO SETTERS!

// Lombok: @Data generates getters AND setters
@Data
public class MutableProfile {
    String displayName;
    String avatarUrl;
    boolean online;
}
```

**Why Lombok wins:** Records are immutable by design — no setters, period.

### Scenario 6: Map Key / Set Element → Record Wins

```java
// Record: auto equals+hashCode = correct key behavior
public record Coordinate(double lat, double lon) {}
var map = new LinkedHashMap<Coordinate, String>();
map.put(new Coordinate(40.7128, -74.006), "NYC");
map.get(new Coordinate(40.7128, -74.006));  // "NYC" — works!

// Lombok: @EqualsAndHashCode needed, easy to forget
@EqualsAndHashCode
public class Coordinate { double lat; double lon; }
```

**Why Record wins:** Auto-generated equals+hashCode = always correct Map/Set behavior.

### Scenario 7: Inheritance Hierarchy → Lombok Wins

```java
// Record: CANNOT extend classes — implicitly final
public record ProductEntity(Long id, String name) extends BaseEntity {}  // WRONG!

// Lombok: works with inheritance
@Getter @Setter
public abstract class BaseEntity {
    Long id;
    Instant createdAt;
}
@Getter @Setter
public class ProductEntity extends BaseEntity {
    String name;
    double price;
}
```

**Why Lombok wins:** Records are implicitly final — cannot extend classes.

### Scenario 8: Singleton / Utility Class → Lombok Wins

```java
// Record: CANNOT do private ctor + static instance
public record ConnectionPool() {}  // WRONG!

// Lombok: @UtilityClass handles this
@UtilityClass
public class ConnectionPool {
    private ConnectionPool INSTANCE = new ConnectionPool();
    public String getStatus() { return "active"; }
}
```

**Why Lombok wins:** Records cannot have private constructors or static instances.

---

## 5. When Lombok Still Wins

![Feature Matrix](src/main/resources/diagrams/feature-matrix.svg)

### Features Records CANNOT Replicate

| Lombok Feature | What It Does | Record Equivalent |
|---|---|---|
| `@Slf4j` | Generates static logger field | **NOT POSSIBLE** |
| `@Synchronized` | Lock object + sync wrapper | **NOT POSSIBLE** |
| `@Cleanup` | Auto-close in try-finally | Use try-with-resources |
| `@With` (auto) | Generates all `withX()` methods | Manual `withX()` methods |
| `@SuperBuilder` | Inheritance-safe builders | **NOT POSSIBLE** |
| `@Jacksonized` | Jackson + Builder integration | Jackson 2.12+ (less control) |
| `@UtilityClass` | Final class + private ctor | **NOT POSSIBLE** |
| `@FieldNameConstants` | Inner class of field names | **NOT POSSIBLE** |
| `@Delegate` | Delegate methods to field | **NOT POSSIBLE** |

### Features Records CAN Replicate

| Lombok Feature | Record Equivalent |
|---|---|
| `@Data` / `@Value` | `record Name(F, F) {}` |
| `@Getter` | Auto-generated `name()` |
| `@Setter` | **NOT POSSIBLE** |
| `@ToString` | Auto-generated |
| `@EqualsAndHashCode` | Auto-generated |
| `@Builder` | Manual builder class |
| `@RequiredArgsConstructor` | Canonical constructor |
| `@AllArgsConstructor` | Canonical constructor |
| `@NoArgsConstructor` | Compact ctor / factory |

---

## 6. Decision Flowchart

![Decision Flowchart](src/main/resources/diagrams/decision-flowchart.svg)

### Quick Decision Guide

**Use RECORD when:**
- Data is immutable (DTO, value object, config)
- You need correct equals/hashCode for free
- Used as Map key or Set element
- Pattern matching / sealed hierarchies
- Zero external dependencies needed

**Use LOMBOK when:**
- Mutable objects (JPA entities, form beans)
- Builder with defaults (`@Builder(defaults=...)`)
- Inheritance hierarchies
- `@NoArgsConstructor` for frameworks (JPA, Jackson)
- `@UtilityClass` / `@Slf4j` / `@Log4j2`
- Selective annotation (`@Getter` only, `@Setter` only)

**Use BOTH when:**
- New projects: records for DTOs, Lombok for entities
- Migration: gradually replace `@Data` with records

---

## 7. Feature Matrix

![Feature Matrix](src/main/resources/diagrams/feature-matrix.svg)

| Feature | Lombok | Record | Winner |
|---|---|---|---|
| Immutability | Manual | JVM-enforced | Record |
| equals/hashCode | `@Data`/`@EqualsAndHashCode` | Auto-generated | Record |
| toString | `@ToString` | Auto-generated | Record |
| Builder | `@Builder` (auto) | Manual class | Lombok |
| Validation | Custom ctor | Compact ctor | Tie |
| Inheritance | Full support | NOT POSSIBLE | Lombok |
| Framework compat | JPA, Jackson, etc. | Jackson 2.12+ only | Lombok |
| Logging | `@Slf4j`, `@Log4j2` | NOT POSSIBLE | Lombok |
| JSON | `@Jacksonized` | Built-in (2.12+) | Record |
| Boilerplate reduction | ~80% | ~98% | Record |

---

## 8. Migration Guide

### Step 1: Identify Lombok DTOs

Look for `@Data` or `@Value` classes that are:
- Immutable (all fields final, no setters)
- Used as Map keys or Set elements
- Not JPA entities

### Step 2: Replace with Records

```java
// BEFORE (Lombok)
@Data
public class UserDto {
    private final String name;
    private final String email;
}

// AFTER (Record)
public record UserDto(String name, String email) {}
```

### Step 3: Update Method Calls

```java
// BEFORE (Lombok)
userDto.getName()    // getter
userDto.toString()   // auto-generated

// AFTER (Record)
userDto.name()       // accessor (no "get" prefix)
userDto.toString()   // auto-generated (same format)
```

### Step 4: Keep Lombok for Entities

```java
// JPA entities — keep Lombok
@Entity
@Getter @Setter @NoArgsConstructor
public class User {
    @Id Long id;
    String name;
}
```

---

## 9. Module Structure

```
lombok-vs-records/
├── pom.xml
├── README.md
└── src/main/java/
    ├── module-info.java
    └── org/abhi/comparison/
        ├── LombokAnnotationDemo.java    ← Every Lombok annotation vs record equivalent
        ├── LombokVsRecordsDemo.java     ← 8 real scenarios comparing when each wins
        └── LombokUseCasesDemo.java      ← Cases where Lombok still wins

src/main/resources/diagrams/
    ├── annotation-equivalence.svg       ← Side-by-side annotation comparison
    ├── decision-flowchart.svg           ← When to use records vs Lombok
    └── feature-matrix.svg              ← Feature-by-feature comparison
```

---

## 10. Running the Demos

### Prerequisites

- **Java 21+** (records are final since Java 16)

### Using Maven

```bash
mvn compile -pl lombok-vs-records

mvn exec:java -pl lombok-vs-records -Dexec.mainClass="org.abhi.comparison.LombokAnnotationDemo"
mvn exec:java -pl lombok-vs-records -Dexec.mainClass="org.abhi.comparison.LombokVsRecordsDemo"
mvn exec:java -pl lombok-vs-records -Dexec.mainClass="org.abhi.comparison.LombokUseCasesDemo"
```

### Using javac Directly

```bash
javac -d out/lombok-vs-records \
  lombok-vs-records/src/main/java/module-info.java \
  lombok-vs-records/src/main/java/org/abhi/comparison/*.java

java --module-path out/lombok-vs-records -m org.abhi.comparison/org.abhi.comparison.LombokAnnotationDemo
java --module-path out/lombok-vs-records -m org.abhi.comparison/org.abhi.comparison.LombokVsRecordsDemo
java --module-path out/lombok-vs-records -m org.abhi.comparison/org.abhi.comparison.LombokUseCasesDemo
```

---

## 11. References

- [Project Lombok Features](https://projectlombok.org/features)
- [JEP 395: Records and Sealed Classes](https://openjdk.org/jeps/395)
- [Java Records Tutorial (Oracle)](https://docs.oracle.com/javase/tutorial/java/records/)
- [When to Use Records vs Lombok (Baeldung)](https://www.baeldung.com/java-records-vs-lombok)
