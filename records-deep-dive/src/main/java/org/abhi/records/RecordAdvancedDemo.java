package org.abhi.records;

import java.util.Objects;

/**
 * Demonstrates advanced record features: compact constructors, custom methods,
 * static fields, validation, and inheritance patterns.
 */
public class RecordAdvancedDemo {

    // ── 1. Compact Constructor — validation without repetition ──
    public record PositiveInt(int value) {
        // Compact constructor: no parameter list, just the body
        // Used for VALIDATION — the compiler still assigns fields after this runs
        public PositiveInt {
            if (value < 0) {
                throw new IllegalArgumentException("Must be non-negative: " + value);
            }
        }
    }

    // ── 2. Canonical Constructor — full control ──
    public record Email(String local, String domain) {
        // Canonical constructor: has parameter list, must assign all fields
        public Email(String local, String domain) {
            Objects.requireNonNull(local, "local must not be null");
            Objects.requireNonNull(domain, "domain must not be null");
            if (local.isBlank()) throw new IllegalArgumentException("local is blank");
            if (!domain.contains(".")) throw new IllegalArgumentException("invalid domain: " + domain);
            this.local = local.toLowerCase();
            this.domain = domain.toLowerCase();
        }
    }

    // ── 3. Custom Instance Methods ──
    public record Temperature(double celsius) {
        public double fahrenheit() {
            return celsius * 9.0 / 5.0 + 32;
        }

        public double kelvin() {
            return celsius + 273.15;
        }

        public boolean isFreezing() {
            return celsius <= 0;
        }

        public boolean isBoiling() {
            return celsius >= 100;
        }

        @Override
        public String toString() {
            return String.format("%.1f°C (%.1f°F)", celsius, fahrenheit());
        }
    }

    // ── 4. Static Fields & Methods ──
    public record Money(double amount, String currency) {
        // Static fields
        public static final Money ZERO_USD = new Money(0, "USD");
        public static final Money ZERO_EUR = new Money(0, "EUR");

        // Static factory methods
        public static Money usd(double amount) {
            return new Money(amount, "USD");
        }

        public static Money eur(double amount) {
            return new Money(amount, "EUR");
        }

        // Static utility method
        public static Money add(Money a, Money b) {
            if (!a.currency.equals(b.currency)) {
                throw new IllegalArgumentException("Currency mismatch: " + a.currency + " vs " + b.currency);
            }
            return new Money(a.amount + b.amount, a.currency);
        }

        public Money withAmount(double newAmount) {
            return new Money(newAmount, currency);
        }

        @Override
        public String toString() {
            return String.format("%s %.2f", currency, amount);
        }
    }

    // ── 5. Generic Record ──
    public record Pair<A, B>(A first, B second) {
        public <C> Pair<A, C> mapSecond(java.util.function.Function<B, C> fn) {
            return new Pair<>(first, fn.apply(second));
        }

        public <C> Pair<C, B> mapFirst(java.util.function.Function<A, C> fn) {
            return new Pair<>(fn.apply(first), second);
        }
    }

    // ── 6. Record with Custom equals() ──
    public record Coordinate(double lat, double lon) {
        // Override equals to use approximate comparison for doubles
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Coordinate other)) return false;
            return Math.abs(lat - other.lat) < 0.0001
                && Math.abs(lon - other.lon) < 0.0001;
        }

        @Override
        public int hashCode() {
            // Consistent with approximate equals
            return Objects.hash(Math.round(lat * 10000), Math.round(lon * 10000));
        }

        @Override
        public String toString() {
            return String.format("(%.4f, %.4f)", lat, lon);
        }
    }

    // ── 7. Sealed Record Hierarchy ──
    public sealed interface JsonValue permits JsonString, JsonNumber, JsonBool, JsonNull {}
    public record JsonString(String value) implements JsonValue {}
    public record JsonNumber(double value) implements JsonValue {}
    public record JsonBool(boolean value) implements JsonValue {}
    public record JsonNull() implements JsonValue {}

    public static String toJson(JsonValue v) {
        return switch (v) {
            case JsonString s -> "\"" + s.value() + "\"";
            case JsonNumber n -> String.valueOf(n.value());
            case JsonBool b   -> String.valueOf(b.value());
            case JsonNull n   -> "null";
        };
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  JAVA RECORDS - ADVANCED FEATURES");
        System.out.println("=".repeat(70));

        demoCompactConstructor();
        demoCanonicalConstructor();
        demoCustomMethods();
        demoStaticFieldsAndFactories();
        demoGenericRecords();
        demoCustomEquals();
        demoSealedRecords();
    }

    // 1. Compact Constructor
    private static void demoCompactConstructor() {
        System.out.println("\n--- 1. Compact Constructor (Validation) ---");
        PositiveInt a = new PositiveInt(42);
        System.out.println("  PositiveInt(42)  : " + a.value());
        PositiveInt b = new PositiveInt(0);
        System.out.println("  PositiveInt(0)   : " + b.value());
        try {
            new PositiveInt(-5);
        } catch (IllegalArgumentException e) {
            System.out.println("  PositiveInt(-5)  : ERROR: " + e.getMessage());
        }
    }

    // 2. Canonical Constructor
    private static void demoCanonicalConstructor() {
        System.out.println("\n--- 2. Canonical Constructor (Full Control) ---");
        Email e1 = new Email("Alice", "Example.COM");
        System.out.println("  Email(\"Alice\", \"Example.COM\") : " + e1.local() + "@" + e1.domain());
        try {
            new Email("", "test.com");
        } catch (IllegalArgumentException e) {
            System.out.println("  Email(\"\", \"test.com\")         : ERROR: " + e.getMessage());
        }
    }

    // 3. Custom Methods
    private static void demoCustomMethods() {
        System.out.println("\n--- 3. Custom Instance Methods ---");
        Temperature freezing = new Temperature(0);
        Temperature boiling = new Temperature(100);
        Temperature body = new Temperature(37.0);

        System.out.println("  " + freezing + " | freezing=" + freezing.isFreezing() + " | boiling=" + freezing.isBoiling());
        System.out.println("  " + boiling + " | freezing=" + boiling.isFreezing() + " | boiling=" + boiling.isBoiling());
        System.out.println("  " + body + " | freezing=" + body.isFreezing() + " | boiling=" + body.isBoiling());
    }

    // 4. Static Fields & Factory Methods
    private static void demoStaticFieldsAndFactories() {
        System.out.println("\n--- 4. Static Fields & Factory Methods ---");
        Money price = Money.usd(29.99);
        Money tax = Money.usd(2.40);
        Money total = Money.add(price, tax);

        System.out.println("  Price  : " + price);
        System.out.println("  Tax    : " + tax);
        System.out.println("  Total  : " + total);
        System.out.println("  ZERO   : " + Money.ZERO_USD);
    }

    // 5. Generic Records
    private static void demoGenericRecords() {
        System.out.println("\n--- 5. Generic Records ---");
        Pair<String, Integer> nameAge = new Pair<>("Alice", 30);
        System.out.println("  Original      : " + nameAge);

        Pair<String, String> nameAgeStr = nameAge.mapSecond(String::valueOf);
        System.out.println("  mapSecond     : " + nameAgeStr);

        Pair<Integer, Integer> upper = nameAge.mapFirst(String::length);
        System.out.println("  mapFirst(len) : " + upper);
    }

    // 6. Custom equals()
    private static void demoCustomEquals() {
        System.out.println("\n--- 6. Custom equals() ---");
        Coordinate c1 = new Coordinate(40.7128, -74.0060);
        Coordinate c2 = new Coordinate(40.71285, -74.00605);
        Coordinate c3 = new Coordinate(51.5074, -0.1278);

        System.out.println("  NYC  : " + c1);
        System.out.println("  Near : " + c2);
        System.out.println("  London: " + c3);
        System.out.println("  NYC.equals(Near)   : " + c1.equals(c2) + " (approx same)");
        System.out.println("  NYC.equals(London) : " + c1.equals(c3));
    }

    // 7. Sealed Records
    private static void demoSealedRecords() {
        System.out.println("\n--- 7. Sealed Record Hierarchy (JSON) ---");
        JsonValue[] json = {
            new JsonString("hello"),
            new JsonNumber(42.0),
            new JsonBool(true),
            new JsonNull(),
        };
        System.out.print("  JSON: [");
        for (int i = 0; i < json.length; i++) {
            System.out.print(toJson(json[i]));
            if (i < json.length - 1) System.out.print(", ");
        }
        System.out.println("]");
    }
}
