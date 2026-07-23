package org.abhi.comparison;

import java.util.Objects;

/**
 * Deep-dive comparison: When to use Lombok vs Records in real scenarios.
 */
public class LombokVsRecordsDemo {

    // ════ Scenario 1: API DTO (Record wins) ════
    // Lombok: @Data public class UserDto { String name; String email; int age; }
    // Record:
    public record UserDto(String name, String email, int age) {}

    // ════ Scenario 2: JPA Entity (Lombok wins — mutable) ════
    // Lombok: @Entity @Getter @Setter @NoArgsConstructor
    // Record: CANNOT be JPA entity (no no-arg ctor, immutable)
    public static class JpaUser {
        private Long id;
        private String name;
        private String email;

        // JPA needs no-arg constructor
        public JpaUser() {}

        public JpaUser(Long id, String name, String email) {
            this.id = id; this.name = name; this.email = email;
        }

        // JPA needs setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        @Override public String toString() { return "JpaUser[id=" + id + ", name=" + name + "]"; }
    }

    // ════ Scenario 3: Builder with defaults (Lombok wins) ════
    // Lombok: @Builder(defaults = {"timeout=30000", "retries=3"})
    // Record: manual builder needed
    public record ApiRequest(String url, String method, int timeout, int retries) {
        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private String url = ""; private String method = "GET";
            private int timeout = 30000; private int retries = 3;
            public Builder url(String u) { this.url = u; return this; }
            public Builder method(String m) { this.method = m; return this; }
            public Builder timeout(int t) { this.timeout = t; return this; }
            public Builder retries(int r) { this.retries = r; return this; }
            public ApiRequest build() { return new ApiRequest(url, method, timeout, retries); }
        }
    }

    // ════ Scenario 4: Value Object with validation (Tie) ════
    // Lombok: @Value + custom constructor validation
    // Record: compact constructor validation
    public record Email(String local, String domain) {
        public Email {
            if (local == null || local.isBlank()) throw new IllegalArgumentException("blank local");
            if (domain == null || !domain.contains(".")) throw new IllegalArgumentException("bad domain");
        }
        // Note: record components are final, so toLowercase needs factory method
        public static Email of(String local, String domain) {
            if (local == null || local.isBlank()) throw new IllegalArgumentException("blank local");
            if (domain == null || !domain.contains(".")) throw new IllegalArgumentException("bad domain");
            return new Email(local.toLowerCase(), domain.toLowerCase());
        }
        public String full() { return local + "@" + domain; }
    }

    // ════ Scenario 5: Mutable DTO (Lombok wins) ════
    // Lombok: @Data (generates setters)
    // Record: impossible
    public static class MutableProfile {
        private String displayName;
        private String avatarUrl;
        private boolean online;

        public MutableProfile(String displayName, String avatarUrl, boolean online) {
            this.displayName = displayName; this.avatarUrl = avatarUrl; this.online = online;
        }

        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }
        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
        public boolean isOnline() { return online; }
        public void setOnline(boolean online) { this.online = online; }

        @Override public String toString() {
            return "MutableProfile[name=" + displayName + ", online=" + online + "]";
        }
    }

    // ════ Scenario 6: Map key / Set element (Record wins) ════
    public record Coordinate(double lat, double lon) {}

    // ════ Scenario 7: Inheritance (Lombok wins) ════
    // Lombok: @Getter @Setter on base class
    // Record: cannot extend classes
    public static abstract class BaseEntity {
        private Long id;
        private java.time.Instant createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public java.time.Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(java.time.Instant t) { this.createdAt = t; }
    }

    public static class ProductEntity extends BaseEntity {
        private String name;
        private double price;

        public String getName() { return name; }
        public void setName(String n) { this.name = n; }
        public double getPrice() { return price; }
        public void setPrice(double p) { this.price = p; }

        @Override public String toString() {
            return "ProductEntity[id=" + getId() + ", name=" + name + ", price=" + price + "]";
        }
    }

    // ════ Scenario 8: Thread-safe singleton (Lombok wins) ════
    // @UtilityClass or @Singleton pattern — records can't do this
    public static class ConnectionPool {
        private static final ConnectionPool INSTANCE = new ConnectionPool();
        private ConnectionPool() {}
        public static ConnectionPool getInstance() { return INSTANCE; }
        public String getStatus() { return "active"; }
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  LOMBOK vs RECORDS — REAL SCENARIO COMPARISON");
        System.out.println("=".repeat(70));

        demoApiDto();
        demoJpaEntity();
        demoBuilder();
        demoValueObject();
        demoMutableObject();
        demoMapKey();
        demoInheritance();
        demoSingleton();
        demoDecisionGuide();
    }

    private static void demoApiDto() {
        System.out.println("\n--- 1. API DTO → RECORD WINS ---");
        UserDto dto = new UserDto("Alice", "alice@example.com", 30);
        System.out.println("  " + dto);
        System.out.println("  Why: immutable, auto equals/hashCode, JSON-serializable");
        System.out.println("  Lombok: @Data works but adds dependency for same result");
    }

    private static void demoJpaEntity() {
        System.out.println("\n--- 2. JPA Entity → LOMBOK WINS ---");
        JpaUser user = new JpaUser(1L, "Bob", "bob@example.com");
        user.setName("Robert");  // JPA needs setters for dirty checking
        System.out.println("  " + user);
        System.out.println("  Why: JPA needs no-arg ctor + setters for dirty checking");
        System.out.println("  Record: CANNOT be JPA entity");
    }

    private static void demoBuilder() {
        System.out.println("\n--- 3. Builder with Defaults → LOMBOK WINS ---");
        ApiRequest req = ApiRequest.builder()
            .url("https://api.example.com")
            .method("POST")
            .build();
        System.out.println("  " + req);
        System.out.println("  Lombok: @Builder(defaults=...) handles defaults automatically");
        System.out.println("  Record: manual builder class (15+ lines)");
    }

    private static void demoValueObject() {
        System.out.println("\n--- 4. Value Object with Validation → TIE ---");
        Email e = Email.of("Alice", "Example.COM");
        System.out.println("  " + e.full());
        System.out.println("  Lombok: @Value + custom ctor with validation");
        System.out.println("  Record: compact ctor + factory method — same result, less code");
    }

    private static void demoMutableObject() {
        System.out.println("\n--- 5. Mutable DTO → LOMBOK WINS ---");
        MutableProfile p = new MutableProfile("Alice", "/img/alice.png", true);
        System.out.println("  Before: " + p);
        p.setDisplayName("Alice W.");
        p.setOnline(false);
        System.out.println("  After:  " + p);
        System.out.println("  Record: IMPOSSIBLE — records are immutable");
    }

    private static void demoMapKey() {
        System.out.println("\n--- 6. Map Key / Set Element → RECORD WINS ---");
        var map = new java.util.LinkedHashMap<Coordinate, String>();
        map.put(new Coordinate(40.7128, -74.006), "NYC");
        map.put(new Coordinate(51.5074, -0.1278), "London");
        System.out.println("  Map: " + map);
        System.out.println("  Lookup: " + map.get(new Coordinate(40.7128, -74.006)));
        System.out.println("  Why: auto equals+hashCode = correct key behavior");
        System.out.println("  Lombok: @EqualsAndHashCode needed, easy to forget");
    }

    private static void demoInheritance() {
        System.out.println("\n--- 7. Inheritance Hierarchy → LOMBOK WINS ---");
        ProductEntity prod = new ProductEntity();
        prod.setId(1L);
        prod.setCreatedAt(java.time.Instant.now());
        prod.setName("Widget");
        prod.setPrice(9.99);
        System.out.println("  " + prod);
        System.out.println("  Record: CANNOT extend classes — implicitly final");
        System.out.println("  Lombok: @Getter/@Setter work with inheritance");
    }

    private static void demoSingleton() {
        System.out.println("\n--- 8. Singleton / Utility Class → LOMBOK WINS ---");
        ConnectionPool pool = ConnectionPool.getInstance();
        System.out.println("  Pool status: " + pool.getStatus());
        System.out.println("  Record: CANNOT do private ctor + static instance");
        System.out.println("  Lombok: @UtilityClass handles this");
    }

    private static void demoDecisionGuide() {
        System.out.println("\n--- DECISION GUIDE ---");
        System.out.println("");
        System.out.println("  Use RECORD when:");
        System.out.println("    + Data is immutable (DTO, value object, config)");
        System.out.println("    + You need correct equals/hashCode for free");
        System.out.println("    + Used as Map key or Set element");
        System.out.println("    + Pattern matching / sealed hierarchies");
        System.out.println("    + You want zero external dependencies");
        System.out.println("");
        System.out.println("  Use LOMBOK when:");
        System.out.println("    + Mutable objects (JPA entities, form beans)");
        System.out.println("    + Builder with defaults (@Builder(defaults=...))");
        System.out.println("    + Inheritance hierarchies");
        System.out.println("    + @NoArgsConstructor for frameworks (JPA, Jackson)");
        System.out.println("    + @UtilityClass / @Slf4j / @Log4j2");
        System.out.println("    + Selective annotation (@Getter only, @Setter only)");
        System.out.println("");
        System.out.println("  Use BOTH when:");
        System.out.println("    + New projects: records for DTOs, Lombok for entities");
        System.out.println("    + Migration: gradually replace @Data with records");
    }
}
