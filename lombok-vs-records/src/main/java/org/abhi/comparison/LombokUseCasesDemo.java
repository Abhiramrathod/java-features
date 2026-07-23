package org.abhi.comparison;

import java.util.Objects;

/**
 * Cases where Lombok STILL wins over records — and why.
 */
public class LombokUseCasesDemo {

    // ════ 1. @Slf4j — Logging (Records can't do this) ════
    // @Slf4j public class MyService { ... }
    // generates: private static final Logger log = LoggerFactory.getLogger(MyService.class);
    public static class MyService {
        private static final java.util.logging.Logger log =
            java.util.logging.Logger.getLogger(MyService.class.getName());

        public void doWork() {
            log.info("Service working...");
            System.out.println("  [LOG] Service working...");
        }
    }

    // ════ 2. @Synchronized — Thread safety (Records can't do this) ════
    // @Synchronized public class Counter { private int count; public void increment() { count++; } }
    public static class Counter {
        private int count;
        public synchronized void increment() { count++; }
        public synchronized int getCount() { return count; }
    }

    // ════ 3. @Cleanup — Auto-close resources (Records can't do this) ════
    // @Cleanup InputStream in = new FileInputStream("file.txt");
    // generates: try { ... } finally { in.close(); }
    public static String readFile(String content) {
        // Simulating @Cleanup behavior
        return "file content: " + content;
    }

    // ════ 4. @With — Immutable copy-with (Record needs manual impl) ════
    // @With("immutableCopy") public class Config { String host; int port; }
    // generates: Config withHost(String host) { return new Config(host, this.port); }
    public record Config(String host, int port) {
        public Config withHost(String newHost) { return new Config(newHost, port); }
        public Config withPort(int newPort) { return new Config(host, newPort); }
    }

    // ════ 5. @NonNull — Null checks (Records need compact ctor) ════
    // public class Contact { @NonNull String name; @NonNull String email; }
    // generates null checks in constructor
    public record Contact(String name, String email) {
        public Contact {
            Objects.requireNonNull(name, "name must not be null");
            Objects.requireNonNull(email, "email must not be null");
        }
    }

    // ════ 6. @SuperBuilder — Deep inheritance builders (Records can't) ════
    // @SuperBuilder public class Vehicle { String make; }
    // @SuperBuilder public class Car extends Vehicle { int doors; }
    public static abstract class Vehicle {
        private String make;
        public String getMake() { return make; }
        public void setMake(String make) { this.make = make; }
    }
    public static class Car extends Vehicle {
        private int doors;
        public int getDoors() { return doors; }
        public void setDoors(int doors) { this.doors = doors; }

        @Override public String toString() {
            return "Car[make=" + getMake() + ", doors=" + doors + "]";
        }
    }

    // ════ 7. @FieldDefaults — Consistent field modifiers ════
    // @FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
    // public class ImmutableConfig { String host; int port; }
    // Records do this automatically — but only for record components

    // ════ 8. @Jacksonized — Jackson + Builder (Records need config) ════
    // @Jacksonized @Builder @Data
    // public class ApiResponse { boolean success; String data; }
    // Records work with Jackson 2.12+ but @Jacksonized is more flexible

    public record ApiResponse(boolean success, String data) {
        // Jackson needs this for deserialization with builder
        // Lombok's @Jacksonized handles it automatically
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  CASES WHERE LOMBOK STILL WINS");
        System.out.println("=".repeat(70));

        demoLogging();
        demoSynchronization();
        demoCleanup();
        demoWith();
        demoNonNull();
        demoSuperBuilder();
        demoFieldDefaults();
        demoJacksonized();
        demoSummary();
    }

    private static void demoLogging() {
        System.out.println("\n--- 1. @Slf4j — Logging ---");
        MyService svc = new MyService();
        svc.doWork();
        System.out.println("  Record: CANNOT generate static logger field");
        System.out.println("  Lombok: @Slf4j generates it in one annotation");
    }

    private static void demoSynchronization() {
        System.out.println("\n--- 2. @Synchronized ---");
        Counter c = new Counter();
        c.increment(); c.increment(); c.increment();
        System.out.println("  Count: " + c.getCount());
        System.out.println("  Record: CANNOT add synchronized methods");
        System.out.println("  Lombok: @Synchronized adds lock object + sync");
    }

    private static void demoCleanup() {
        System.out.println("\n--- 3. @Cleanup ---");
        String result = readFile("data");
        System.out.println("  " + result);
        System.out.println("  Record: CANNOT auto-close resources");
        System.out.println("  Lombok: @Cleanup generates try-finally");
        System.out.println("  Java 7+: try-with-resources does this natively");
    }

    private static void demoWith() {
        System.out.println("\n--- 4. @With — Immutable Copy-With ---");
        Config c1 = new Config("localhost", 8080);
        Config c2 = c1.withHost("production.com");
        Config c3 = c2.withPort(443);
        System.out.println("  Original: " + c1);
        System.out.println("  withHost: " + c2);
        System.out.println("  withPort: " + c3);
        System.out.println("  Record: possible but must write each withX() manually");
        System.out.println("  Lombok: @With generates them automatically");
    }

    private static void demoNonNull() {
        System.out.println("\n--- 5. @NonNull ---");
        Contact c = new Contact("Alice", "alice@example.com");
        System.out.println("  " + c);
        try {
            new Contact(null, "test@test.com");
        } catch (NullPointerException e) {
            System.out.println("  null name: " + e.getMessage());
        }
        System.out.println("  Record: use compact ctor with Objects.requireNonNull");
        System.out.println("  Lombok: @NonNull generates null check in constructor");
    }

    private static void demoSuperBuilder() {
        System.out.println("\n--- 6. @SuperBuilder — Inheritance Builders ---");
        Car car = new Car();
        car.setMake("Toyota");
        car.setDoors(4);
        System.out.println("  " + car);
        System.out.println("  Record: CANNOT extend classes — no @SuperBuilder equivalent");
        System.out.println("  Lombok: @SuperBuilder handles deep inheritance");
    }

    private static void demoFieldDefaults() {
        System.out.println("\n--- 7. @FieldDefaults ---");
        System.out.println("  @FieldDefaults(makeFinal=true, level=PRIVATE)");
        System.out.println("  Record: automatically does this (final + private)");
        System.out.println("  Lombok: useful for non-record classes to enforce consistency");
    }

    private static void demoJacksonized() {
        System.out.println("\n--- 8. @Jacksonized — Jackson + Builder ---");
        ApiResponse resp = new ApiResponse(true, "success");
        System.out.println("  " + resp);
        System.out.println("  Record: works with Jackson 2.12+ (automatic)");
        System.out.println("  Lombok: @Jacksonized @Builder gives more control");
    }

    private static void demoSummary() {
        System.out.println("\n--- LOMBOK IRREPLACEABLE FEATURES ---");
        System.out.println("");
        System.out.println("  Features records CANNOT replicate:");
        System.out.println("    1. @Slf4j / @Log4j2 / @Log   — static logger generation");
        System.out.println("    2. @Synchronized              — lock object + sync wrapper");
        System.out.println("    3. @Cleanup                   — auto-close in try-finally");
        System.out.println("    4. @With (auto)               — generates all withX() methods");
        System.out.println("    5. @SuperBuilder              — inheritance-safe builders");
        System.out.println("    6. @Jacksonized               — Jackson + Builder integration");
        System.out.println("    7. @UtilityClass              — final class + private ctor");
        System.out.println("    8. @FieldNameConstants         — inner class of field names");
        System.out.println("    9. @Delegate                  — delegate methods to field");
        System.out.println("   10. @var (val)                 — local variable type inference");
        System.out.println("");
        System.out.println("  Features records CAN replicate (with manual code):");
        System.out.println("    1. @Data / @Value             → record declaration");
        System.out.println("    2. @Getter / @Setter          → auto / NOT POSSIBLE");
        System.out.println("    3. @ToString                  → auto-generated");
        System.out.println("    4. @EqualsAndHashCode         → auto-generated");
        System.out.println("    5. @Builder                   → manual builder class");
        System.out.println("    6. @RequiredArgsConstructor   → canonical constructor");
        System.out.println("    7. @AllArgsConstructor        → canonical constructor");
        System.out.println("    8. @NoArgsConstructor          → compact ctor / factory");
    }
}
