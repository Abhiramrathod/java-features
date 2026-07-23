package org.abhi.comparison;

import java.util.Objects;

/**
 * Side-by-side: Every Lombok annotation and its Record equivalent.
 *
 * NOTE: This demo runs WITHOUT Lombok — it shows the code that Lombok
 * would generate alongside the equivalent record declaration, so you
 * can see exactly what each annotation does vs what a record provides.
 */
public class LombokAnnotationDemo {

    // ════════════════════════════════════════════════════════════════════
    // 1. @Data — Full DTO (getters, setters, equals, hashCode, toString)
    // ════════════════════════════════════════════════════════════════════

    // --- Lombok equivalent (what @Data generates) ---
    public static class LombokUser {
        private final String name;
        private final int age;

        public LombokUser(String name, int age) { this.name = name; this.age = age; }
        public String getName() { return name; }
        public int getAge() { return age; }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof LombokUser u)) return false;
            return age == u.age && Objects.equals(name, u.name);
        }
        @Override public int hashCode() { return Objects.hash(name, age); }
        @Override public String toString() { return "LombokUser(name=" + name + ", age=" + age + ")"; }
    }

    // --- Record equivalent ---
    public record User(String name, int age) {}

    // ════════════════════════════════════════════════════════════════════
    // 2. @Value — Immutable DTO (final class, final fields, no setters)
    // ════════════════════════════════════════════════════════════════════

    // --- Lombok @Value generates the same as @Data but immutable ---
    // public @Value class Point { int x; int y; }
    // becomes: public final class Point { private final int x; private final int y; ... }

    // --- Record equivalent:天然 immutable ---
    public record Point(int x, int y) {}

    // ════════════════════════════════════════════════════════════════════
    // 3. @Getter / @Setter — Individual access control
    // ════════════════════════════════════════════════════════════════════

    // --- Lombok: @Getter on class, @Setter on specific field ---
    // @Getter @Setter
    // public class Config {
    //     private String host;
    //     private final int port;  // @Getter only (final = no setter)
    // }

    // --- Record: getters only (no setters — immutable) ---
    public record Config(String host, int port) {}
    // For mutable Config, you'd still need a class with @Setter

    // ════════════════════════════════════════════════════════════════════
    // 4. @Builder — Fluent builder pattern
    // ════════════════════════════════════════════════════════════════════

    // --- Lombok: @Builder generates builder class automatically ---
    // @Builder
    // public class HttpRequest { String method; String url; int timeout; }
    // HttpRequest req = HttpRequest.builder().method("GET").url("/api").timeout(5000).build();

    // --- Record: manual builder (no auto-builder in records) ---
    public record HttpRequest(String method, String url, int timeout) {
        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private String method = "GET"; private String url = ""; private int timeout = 30000;
            public Builder method(String m) { this.method = m; return this; }
            public Builder url(String u) { this.url = u; return this; }
            public Builder timeout(int t) { this.timeout = t; return this; }
            public HttpRequest build() { return new HttpRequest(method, url, timeout); }
        }
    }

    // ════════════════════════════════════════════════════════════════════
    // 5. @ToString — Custom toString
    // ════════════════════════════════════════════════════════════════════

    // --- Lombok: @ToString(exclude = {"password"}) ---
    // @ToString(exclude = {"password"})
    // public class Account { String name; String password; }

    // --- Record: override toString ---
    public record Account(String name, String password) {
        @Override
        public String toString() {
            return "Account[name=" + name + ", password=***]";  // hide password
        }
    }

    // ════════════════════════════════════════════════════════════════════
    // 6. @EqualsAndHashCode
    // ════════════════════════════════════════════════════════════════════

    // --- Lombok: @EqualsAndHashCode(of = {"id"}) ---
    // @EqualsAndHashCode(of = {"id"})
    // public class Entity { Long id; String name; }

    // --- Record: override equals/hashCode to exclude fields ---
    public record Entity(Long id, String name, String transientField) {
        @Override public boolean equals(Object o) {
            if (!(o instanceof Entity e)) return false;
            return Objects.equals(id, e.id);  // only compare id
        }
        @Override public int hashCode() { return Objects.hash(id); }
    }

    // ════════════════════════════════════════════════════════════════════
    // 7. @RequiredArgsConstructor
    // ════════════════════════════════════════════════════════════════════

    // --- Lombok: constructor for final fields only ---
    // @RequiredArgsConstructor
    // public class Service { private final Repository repo; private final Config config; }

    // --- Record: canonical constructor for ALL components ---
    public record Service(Repository repo, Config config) {}

    // Placeholder types for the demo
    public interface Repository { String findById(long id); }
    public record InMemoryRepository() implements Repository {
        public String findById(long id) { return "Entity-" + id; }
    }

    // ════════════════════════════════════════════════════════════════════
    // 8. @NoArgsConstructor / @AllArgsConstructor
    // ════════════════════════════════════════════════════════════════════

    // --- Lombok: generate specific constructors ---
    // @NoArgsConstructor @AllArgsConstructor
    // public class Product { String name; double price; int stock; }

    // --- Record: only canonical constructor (no no-arg) ---
    public record Product(String name, double price, int stock) {
        // Compact constructor for validation
        public Product {
            if (price < 0) throw new IllegalArgumentException("Price cannot be negative");
            if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative");
        }
        // Factory method as alternative to no-arg constructor
        public static Product empty() { return new Product("", 0.0, 0); }
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  LOMBOK ANNOTATIONS vs RECORDS — EQUIVALENCE MAP");
        System.out.println("=".repeat(70));

        demoData();
        demoValue();
        demoGetterSetter();
        demoBuilder();
        demoToString();
        demoEqualsAndHashCode();
        demoRequiredArgsConstructor();
        demoAllArgsConstructor();
        demoSummaryTable();
    }

    private static void demoData() {
        System.out.println("\n--- 1. @Data vs record ---");
        LombokUser lu = new LombokUser("Alice", 30);
        User ru = new User("Alice", 30);

        System.out.println("  @Data LombokUser : " + lu + " (getName=" + lu.getName() + ")");
        System.out.println("  record User      : " + ru + " (name=" + ru.name() + ")");
        System.out.println("  Both have equals/hashCode/toString");
        System.out.println("  Record: name() not getName()");
    }

    private static void demoValue() {
        System.out.println("\n--- 2. @Value vs record ---");
        Point p1 = new Point(3, 4);
        Point p2 = new Point(3, 4);
        System.out.println("  @Value Point: " + p1);
        System.out.println("  record Point: " + p1);
        System.out.println("  Both immutable. Records are immutable by JVM enforcement.");
    }

    private static void demoGetterSetter() {
        System.out.println("\n--- 3. @Getter/@Setter vs record ---");
        Config c = new Config("localhost", 8080);
        System.out.println("  @Getter Config: host=" + c.host() + " port=" + c.port());
        System.out.println("  Record: no setters possible — immutable by design");
        System.out.println("  If you need setters, you still need a class + @Setter");
    }

    private static void demoBuilder() {
        System.out.println("\n--- 4. @Builder vs record + manual builder ---");
        HttpRequest req = HttpRequest.builder()
            .method("POST")
            .url("https://api.example.com")
            .timeout(5000)
            .build();
        System.out.println("  @Builder: auto-generated builder class");
        System.out.println("  Record   : " + req);
        System.out.println("  Record requires manual builder (or use a library)");
    }

    private static void demoToString() {
        System.out.println("\n--- 5. @ToString vs record toString override ---");
        Account a = new Account("admin", "secret123");
        System.out.println("  @ToString(exclude=password): " + a);
        System.out.println("  Record: override toString() to hide fields");
    }

    private static void demoEqualsAndHashCode() {
        System.out.println("\n--- 6. @EqualsAndHashCode(of=id) vs record override ---");
        Entity e1 = new Entity(1L, "Alice", "transient");
        Entity e2 = new Entity(1L, "Bob", "different");
        Entity e3 = new Entity(2L, "Alice", "transient");

        System.out.println("  e1: " + e1);
        System.out.println("  e2: " + e2 + " (same id as e1)");
        System.out.println("  e3: " + e3 + " (different id)");
        System.out.println("  e1.equals(e2): " + e1.equals(e2) + " (same id)");
        System.out.println("  e1.equals(e3): " + e1.equals(e3) + " (different id)");
    }

    private static void demoRequiredArgsConstructor() {
        System.out.println("\n--- 7. @RequiredArgsConstructor vs record ---");
        Repository repo = new InMemoryRepository();
        Config config = new Config("localhost", 8080);
        Service svc = new Service(repo, config);
        System.out.println("  @RequiredArgsConstructor: ctor for final fields only");
        System.out.println("  Record: canonical ctor for ALL components: " + svc);
    }

    private static void demoAllArgsConstructor() {
        System.out.println("\n--- 8. @AllArgsConstructor vs record ---");
        Product p1 = new Product("Widget", 9.99, 100);
        System.out.println("  @AllArgsConstructor: " + p1);
        try {
            new Product("Bad", -5.0, 10);
        } catch (IllegalArgumentException e) {
            System.out.println("  Record compact ctor validation: " + e.getMessage());
        }
        Product p2 = Product.empty();
        System.out.println("  Record factory method: " + p2);
    }

    private static void demoSummaryTable() {
        System.out.println("\n--- SUMMARY: Lombok vs Record ---");
        System.out.println("+---------------------+-----------------------------+-----------------------------+");
        System.out.println("| Lombok Annotation   | Record Equivalent           | Notes                       |");
        System.out.println("+---------------------+-----------------------------+-----------------------------+");
        System.out.println("| @Data               | record Name(F, F) {}        | Record = immutable @Data    |");
        System.out.println("| @Value              | record Name(F, F) {}        | Identical behavior          |");
        System.out.println("| @Getter             | Auto-generated              | name() not getName()        |");
        System.out.println("| @Setter             | NOT POSSIBLE                | Records are immutable       |");
        System.out.println("| @Builder            | Manual builder class        | Records have no auto-builder|");
        System.out.println("| @ToString           | Auto-generated              | Override to customize       |");
        System.out.println("| @EqualsAndHashCode  | Auto-generated              | Override to customize       |");
        System.out.println("| @RequiredArgsConstructor | Canonical ctor        | Record: all components      |");
        System.out.println("| @NoArgsConstructor  | NOT POSSIBLE (default)      | Compact ctor possible       |");
        System.out.println("| @AllArgsConstructor | Canonical ctor              | Identical                   |");
        System.out.println("+---------------------+-----------------------------+-----------------------------+");
    }
}
