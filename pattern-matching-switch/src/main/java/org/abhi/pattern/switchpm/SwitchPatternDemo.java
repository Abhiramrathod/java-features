package org.abhi.pattern.switchpm;

/**
 * Demonstrates Java 21 Pattern Matching for switch (JEP 441) — basic type patterns.
 *
 * Before Java 21:
 *   - switch only worked with primitives, String, and enums
 *   - Type checks required verbose if-else chains with instanceof
 *
 * After Java 21:
 *   - switch works with any reference type via type patterns
 *   - Pattern variables are automatically scoped to the case body
 *   - case null replaces the old NPE-on-null behavior
 *   - No need for .equals() or explicit casts
 */
public class SwitchPatternDemo {

    // ── Simple sealed hierarchy for demonstration ──
    sealed interface Shape permits Circle, Rectangle, Triangle {}
    record Circle(double radius) implements Shape {}
    record Rectangle(double width, double height) implements Shape {}
    record Triangle(double base, double height) implements Shape {}

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  JAVA 21 PATTERN MATCHING FOR switch — BASIC TYPE PATTERNS");
        System.out.println("=".repeat(70));

        demoTypePattern();
        demoNullHandling();
        demoMultiplePatterns();
        demoPatternWithExpression();
        demoClassicVsPattern();
    }

    // ────────────────────────────────────────────────────────────────────
    // 1. Type Pattern — no more instanceof + cast
    // ────────────────────────────────────────────────────────────────────
    private static void demoTypePattern() {
        System.out.println("\n--- 1. Type Pattern in switch ---");

        Object obj1 = "Hello, Java 21!";
        Object obj2 = 42;
        Object obj3 = 3.14;
        Object obj4 = new int[]{1, 2, 3};

        System.out.println("  describe(\"Hello, Java 21!\") : " + describe(obj1));
        System.out.println("  describe(42)                : " + describe(obj2));
        System.out.println("  describe(3.14)              : " + describe(obj3));
        System.out.println("  describe(new int[]{1,2,3})  : " + describe(obj4));
    }

    private static String describe(Object obj) {
        // Java 21: type pattern — pattern variable 's' is in scope inside the case
        return switch (obj) {
            case String s  -> "String of length " + s.length() + ": \"" + s + "\"";
            case Integer i -> "Integer: " + i;
            case Double d  -> "Double: " + d;
            case int[] arr -> "int array of length " + arr.length;
            default        -> "Unknown type: " + obj.getClass().getSimpleName();
        };
    }

    // ────────────────────────────────────────────────────────────────────
    // 2. Null Handling — case null (new in Java 21)
    // ────────────────────────────────────────────────────────────────────
    private static void demoNullHandling() {
        System.out.println("\n--- 2. case null — Null Safety ---");

        String[] inputs = {"hello", null, "WORLD", "", null};

        for (String input : inputs) {
            System.out.println("  process(\"" + input + "\") → " + process(input));
        }
    }

    private static String process(String s) {
        // Java 21: case null handles null explicitly — no NPE!
        return switch (s) {
            case null      -> "got null";
            case String t  when t.isEmpty() -> "empty string";
            case String t  -> "string: " + t.toUpperCase();
        };
    }

    // ────────────────────────────────────────────────────────────────────
    // 3. Multiple Cases for Related Types
    // ────────────────────────────────────────────────────────────────────
    private static void demoMultiplePatterns() {
        System.out.println("\n--- 3. Pattern Matching for Numeric & Other Types ---");

        Object[] values = {1, 2.0, 'A', "hello", true, 42L};

        for (Object val : values) {
            System.out.println("  classify(" + val.getClass().getSimpleName() + ") -> " + classify(val));
        }
    }

    private static String classify(Object obj) {
        return switch (obj) {
            case Integer i -> "Integer: " + i;
            case Long l    -> "Long: " + l;
            case Double d  -> "Double: " + d;
            case Float f   -> "Float: " + f;
            case Character c -> "Character: '" + c + "'";
            case String s  -> "String: \"" + s + "\"";
            case Boolean b -> "Boolean: " + b;
            default        -> "Other: " + obj.getClass();
        };
    }

    // ────────────────────────────────────────────────────────────────────
    // 4. switch as an Expression (arrow syntax)
    // ────────────────────────────────────────────────────────────────────
    private static void demoPatternWithExpression() {
        System.out.println("\n--- 4. switch as Expression with Pattern Matching ---");

        Shape[] shapes = {
            new Circle(5.0),
            new Rectangle(4.0, 6.0),
            new Triangle(3.0, 8.0),
        };

        for (Shape shape : shapes) {
            System.out.println("  area(" + shape + ") = " + String.format("%.2f", area(shape)));
        }
    }

    private static double area(Shape shape) {
        return switch (shape) {
            case Circle c       -> Math.PI * c.radius() * c.radius();
            case Rectangle r    -> r.width() * r.height();
            case Triangle t     -> 0.5 * t.base() * t.height();
            // No default needed — sealed class guarantees exhaustiveness!
        };
    }

    // ────────────────────────────────────────────────────────────────────
    // 5. Classic instanceof vs Pattern Matching
    // ────────────────────────────────────────────────────────────────────
    private static void demoClassicVsPattern() {
        System.out.println("\n--- 5. Classic instanceof vs Pattern Matching ---");

        Object obj = "Java 21";

        // BEFORE Java 21 (verbose)
        String before;
        if (obj instanceof String) {
            before = ((String) obj).toUpperCase();
        } else {
            before = "not a string";
        }
        System.out.println("  Before: " + before);

        // AFTER Java 21 (concise)
        String after = switch (obj) {
            case String s -> s.toUpperCase();
            default       -> "not a string";
        };
        System.out.println("  After : " + after);
    }
}
