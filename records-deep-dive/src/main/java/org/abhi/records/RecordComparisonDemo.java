package org.abhi.records;

import java.util.Objects;

/**
 * Comprehensive comparison: Record vs Class vs Enum — when to use what, pros and cons.
 */
public class RecordComparisonDemo {

    // ════ RECORD ════
    public record Point(int x, int y) {}

    // ════ CLASS (equivalent manual implementation) ════
    public static class ClassicalPoint {
        private final int x;
        private final int y;

        public ClassicalPoint(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int x() { return x; }
        public int y() { return y; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ClassicalPoint other)) return false;
            return x == other.x && y == other.y;
        }

        @Override
        public int hashCode() { return Objects.hash(x, y); }

        @Override
        public String toString() {
            return "ClassicalPoint[x=" + x + ", y=" + y + "]";
        }
    }

    // ════ MUTABLE CLASS (what records CANNOT do) ════
    public static class MutablePoint {
        private int x;
        private int y;

        public MutablePoint(int x, int y) { this.x = x; this.y = y; }
        public int x() { return x; }
        public int y() { return y; }
        public void setX(int x) { this.x = x; }
        public void setY(int y) { this.y = y; }

        @Override
        public String toString() { return "MutablePoint[x=" + x + ", y=" + y + "]"; }
    }

    // ════ ENUM ════
    public enum Direction {
        NORTH, SOUTH, EAST, WEST;

        public Direction opposite() {
            return switch (this) {
                case NORTH -> SOUTH;
                case SOUTH -> NORTH;
                case EAST  -> WEST;
                case WEST  -> EAST;
            };
        }
    }

    // ════ RECORD with validation ════
    public record EmailAddress(String local, String domain) {
        public EmailAddress {
            if (local == null || local.isBlank()) throw new IllegalArgumentException("local is blank");
            if (domain == null || !domain.contains(".")) throw new IllegalArgumentException("bad domain");
        }
        public String full() { return local + "@" + domain; }
    }

    // ════ SEALED INTERFACE + RECORDS ════
    public sealed interface Shape permits Circle, Rectangle, Square {}
    public record Circle(double radius) implements Shape {}
    public record Rectangle(double w, double h) implements Shape {}
    public record Square(double side) implements Shape {}

    public static double area(Shape s) {
        return switch (s) {
            case Circle c    -> Math.PI * c.radius() * c.radius();
            case Rectangle r -> r.w() * r.h();
            case Square sq   -> sq.side() * sq.side();
        };
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  RECORD vs CLASS vs ENUM - COMPARISON & PROS/CONS");
        System.out.println("=".repeat(70));

        demoBoilerplateReduction();
        demoImmutabilityComparison();
        demoWhenToUseWhat();
        demoRecordLimitations();
        demoProsAndCons();
    }

    private static void demoBoilerplateReduction() {
        System.out.println("\n--- 1. Boilerplate Reduction ---");
        System.out.println("  Record:    record Point(int x, int y) {}  ← 1 line");
        System.out.println("  Classical: ClassicalPoint                 ← ~30 lines");
        System.out.println("");

        Point p1 = new Point(3, 4);
        ClassicalPoint p2 = new ClassicalPoint(3, 4);

        System.out.println("  Record     toString: " + p1);
        System.out.println("  Classical  toString: " + p2);
        System.out.println("  Both have auto-generated equals/hashCode/toString");
    }

    private static void demoImmutabilityComparison() {
        System.out.println("\n--- 2. Immutability ---");

        // Record: immutable
        Point pt = new Point(1, 2);
        System.out.println("  Record    : " + pt + " (final fields, no setters)");

        // Mutable class: can change
        MutablePoint mp = new MutablePoint(1, 2);
        System.out.println("  Mutable   : " + mp + " (can change)");
        mp.setX(10);
        mp.setY(20);
        System.out.println("  After set : " + mp);
        System.out.println("  Record CANNOT do this — all fields are final");
    }

    private static void demoWhenToUseWhat() {
        System.out.println("\n--- 3. When to Use What ---");
        System.out.println("");
        System.out.println("  USE RECORD when:");
        System.out.println("    - Data carrier / DTO / Value Object");
        System.out.println("    - Immutable data with auto equals/hashCode/toString");
        System.out.println("    - Map keys or Set elements");
        System.out.println("    - Stream intermediaries (Pair, Tuple, Result)");
        System.out.println("");
        System.out.println("  USE CLASS when:");
        System.out.println("    - Mutable state is needed");
        System.out.println("    - Complex behavior with invariants");
        System.out.println("    - Singleton pattern");
        System.out.println("    - Inheritance hierarchy with mutable fields");
        System.out.println("");
        System.out.println("  USE ENUM when:");
        System.out.println("    - Fixed set of constants");
        System.out.println("    - State machines, strategies");
        System.out.println("    - Singleton per constant");

        System.out.println("\n  --- Examples ---");
        System.out.println("  Record : Point, EmailAddress, Money, ApiResponse, Pair");
        System.out.println("  Class  : StringBuilder, Thread, HttpClient (mutable)");
        System.out.println("  Enum   : Direction, TimeUnit, DayOfWeek");
    }

    private static void demoRecordLimitations() {
        System.out.println("\n--- 4. Record Limitations ---");

        // Cannot be mutable
        System.out.println("  [X] Cannot add mutable instance fields");
        System.out.println("  [X] Cannot extend classes (records are implicitly final)");
        System.out.println("  [X] Cannot declare instance fields beyond record components");
        System.out.println("  [X] Cannot have instance initializers");
        System.out.println("  [X] Cannot define a no-arg constructor (unless compact)");

        // But CAN:
        System.out.println("\n  [V] CAN have static fields");
        System.out.println("  [V] CAN have static methods and factory methods");
        System.out.println("  [V] CAN implement interfaces");
        System.out.println("  [V] CAN have compact canonical constructors (validation)");
        System.out.println("  [V] CAN override equals/hashCode/toString");
        System.out.println("  [V] CAN be generic");
        System.out.println("  [V] CAN be used in pattern matching");

        // Demonstrate interface implementation
        System.out.println("\n  --- Records implementing interfaces ---");
        Shape[] shapes = {new Circle(5), new Rectangle(4, 6), new Square(3)};
        for (Shape s : shapes) {
            System.out.println("  area(" + s.getClass().getSimpleName() + ") = " + String.format("%.2f", area(s)));
        }

        // Demonstrate sealed + records
        System.out.println("\n  --- Sealed + Records = Exhaustive Pattern Matching ---");
        System.out.println("  Compiler verifies all Shape subtypes are handled");
    }

    private static void demoProsAndCons() {
        System.out.println("\n--- 5. Pros & Cons Summary ---");
        System.out.println("");
        System.out.println("  +-----------------------------+-----------------------------------+");
        System.out.println("  | PROS                        | CONS                              |");
        System.out.println("  +-----------------------------+-----------------------------------+");
        System.out.println("  | Minimal boilerplate         | Immutable only (no setters)       |");
        System.out.println("  | Auto equals/hashCode/toString| Cannot extend classes            |");
        System.out.println("  | Immutable by design         | Cannot add non-component fields   |");
        System.out.println("  | Perfect for value objects   | No no-arg constructor (default)   |");
        System.out.println("  | Works with pattern matching | Not suitable for mutable objects  |");
        System.out.println("  | Serializable by default     | Cannot customize serialization    |");
        System.out.println("  | Great Map/Set keys          | May need compact ctor for valid.  |");
        System.out.println("  | Sealed hierarchies work    | Learning curve for Java veterans  |");
        System.out.println("  +-----------------------------+-----------------------------------+");

        // Email validation example
        System.out.println("\n  --- Email Validation via Compact Constructor ---");
        EmailAddress e1 = new EmailAddress("alice", "example.com");
        System.out.println("  Valid  : " + e1.full());
        try {
            new EmailAddress("", "bad");
        } catch (IllegalArgumentException ex) {
            System.out.println("  Invalid: " + ex.getMessage());
        }
    }
}
