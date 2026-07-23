package org.abhi.pattern.switchpm;

/**
 * Demonstrates guarded patterns (when clauses) and null handling in Java 21 switch.
 */
public class GuardedPatternsDemo {

    record Order(int id, String customer, double amount, boolean isPremium) {}

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  JAVA 21 PATTERN MATCHING - GUARDED PATTERNS & NULL HANDLING");
        System.out.println("=".repeat(70));

        demoNullHandling();
        demoWhenGuard();
        demoComplexGuards();
        demoPatternOrdering();
    }

    // 1. Null Handling
    private static void demoNullHandling() {
        System.out.println("\n--- 1. case null - Safe Null Handling ---");
        String[] inputs = {"Hello", null, "", "Java", null};
        for (String s : inputs) {
            System.out.println("  check(\"" + s + "\") -> " + checkString(s));
        }

        System.out.println("\n  --- null with different types ---");
        Object[] objects = {null, 42, "text", 3.14, null};
        for (Object obj : objects) {
            System.out.println("  format(" + (obj == null ? "null" : obj.getClass().getSimpleName()) + ") -> " + format(obj));
        }
    }

    private static String checkString(String s) {
        return switch (s) {
            case null  -> "null detected - safe handling!";
            case String t when t.isEmpty() -> "empty string";
            case String t when t.length() < 5 -> "short string: \"" + t + "\"";
            case String t -> "long string: \"" + t + "\" (" + t.length() + " chars)";
        };
    }

    private static String format(Object obj) {
        return switch (obj) {
            case null -> "null value";
            case Integer i when i > 0 -> "positive int: " + i;
            case Integer i when i < 0 -> "negative int: " + i;
            case Integer i -> "zero";
            case String s when s.isEmpty() -> "empty string";
            case String s -> "string: \"" + s + "\"";
            case Double d -> "double: " + d;
            default -> "other";
        };
    }

    // 2. when Guard
    private static void demoWhenGuard() {
        System.out.println("\n--- 2. when Guard - Conditional Patterns ---");
        Integer[] numbers = {-5, 0, 3, 7, 12, -1, 100};
        for (Integer n : numbers) {
            System.out.println("  classify(" + n + ") -> " + classifyNumber(n));
        }
    }

    private static String classifyNumber(Integer n) {
        return switch (n) {
            case Integer i when i < 0       -> "negative";
            case Integer i when i == 0      -> "zero";
            case Integer i when i <= 10     -> "small positive (" + i + ")";
            case Integer i when i <= 100    -> "medium positive (" + i + ")";
            case Integer i                  -> "large positive (" + i + ")";
        };
    }

    // 3. Complex Guards
    private static void demoComplexGuards() {
        System.out.println("\n--- 3. Complex Guards - Real-World Conditions ---");
        Order[] orders = {
            new Order(1, "Alice", 250.0, true),
            new Order(2, "Bob", 50.0, false),
            new Order(3, "Charlie", 1000.0, true),
            new Order(4, "Diana", 15.0, false),
            new Order(5, "Eve", 500.0, true),
        };
        for (Order order : orders) {
            System.out.println("  Order #" + order.id() + " -> " + processOrder(order));
        }
    }

    private static String processOrder(Order o) {
        return switch (o) {
            case Order ord when ord.isPremium() && ord.amount() >= 500
                -> "VIP bulk order: " + ord.customer() + " ($" + ord.amount() + ")";
            case Order ord when ord.isPremium()
                -> "VIP order: " + ord.customer() + " ($" + ord.amount() + ")";
            case Order ord when ord.amount() >= 100
                -> "Standard large order: " + ord.customer() + " ($" + ord.amount() + ")";
            case Order ord when ord.amount() < 20
                -> "Small order - consider free shipping: " + ord.customer() + " ($" + ord.amount() + ")";
            case Order ord
                -> "Standard order: " + ord.customer() + " ($" + ord.amount() + ")";
        };
    }

    // 4. Pattern Ordering
    private static void demoPatternOrdering() {
        System.out.println("\n--- 4. Pattern Ordering - Specific Before General ---");
        Object[] values = {42, "hello", 3.14, 'X', new int[]{1, 2}};
        for (Object v : values) {
            System.out.println("  order(" + v.getClass().getSimpleName() + ") -> " + orderExample(v));
        }
        System.out.println("\n  Rule: Number n before Integer i -> COMPILE ERROR (unreachable)");
    }

    private static String orderExample(Object obj) {
        return switch (obj) {
            case Integer i -> "Integer: " + i;
            case Double d  -> "Double: " + d;
            case Number n  -> "Other Number: " + n;
            case String s  -> "String: \"" + s + "\"";
            case Character c -> "Char: '" + c + "'";
            case int[] a   -> "int[" + a.length + "]";
            default        -> "Unknown";
        };
    }
}
