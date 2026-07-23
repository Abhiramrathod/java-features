package org.abhi.pattern.switchpm.record;

/**
 * Demonstrates record pattern matching (deconstruction patterns) in Java 21.
 *
 * Record patterns allow you to match a record and destructure its components
 * in a single expression, eliminating manual accessor calls.
 *
 * Key features:
 *   - record Pattern(R1 r1, R2 r2) — deconstructs components
 *   - Nested deconstruction: Point(int x, int y)
 *   - Component patterns: case Point(int x, _) where _ is unnamed
 *   - Works with type inference: case Point(var x, var y)
 */
public class RecordPatternsDemo {

    // ── Domain records ──
    record Point(int x, int y) {}
    record Line(Point start, Point end) {}
    record Person(String name, int age, Address address) {}
    record Address(String street, String city, String zip) {}
    record Result<T>(boolean success, T value, String error) {}
    record Pair<A, B>(A first, B second) {}
    record Triangle(Point a, Point b, Point c) {}
    record Color(int r, int g, int b) {}

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  JAVA 21 PATTERN MATCHING - RECORD DECONSTRUCTION");
        System.out.println("=".repeat(70));

        demoBasicDeconstruction();
        demoNestedDeconstruction();
        demoComponentPatterns();
        demoRealWorldExample();
        demoGenericRecords();
    }

    // 1. Basic record deconstruction
    private static void demoBasicDeconstruction() {
        System.out.println("\n--- 1. Basic Record Deconstruction ---");
        Point[] points = {new Point(0, 0), new Point(5, 5), new Point(-3, 7), new Point(0, 4)};

        for (Point p : points) {
            System.out.println("  describe(" + p + ") -> " + describePoint(p));
        }
    }

    private static String describePoint(P oint p) {
        // Java 21: deconstruct Point into x and y directly
        return switch (p) {
            case Point(int x, int y) when x == 0 && y == 0 -> "origin";
            case Point(int x, int y) when x == 0           -> "on Y-axis at y=" + y;
            case Point(int x, int y) when y == 0           -> "on X-axis at x=" + x;
            case Point(int x, int y) when x == y           -> "on diagonal at (" + x + ")";
            case Point(int x, int y)                       -> "point (" + x + ", " + y + ")";
        };
    }

    // 2. Nested deconstruction
    private static void demoNestedDeconstruction() {
        System.out.println("\n--- 2. Nested Deconstruction ---");
        Line[] lines = {
            new Line(new Point(0, 0), new Point(5, 5)),
            new Line(new Point(1, 0), new Point(1, 10)),
            new Line(new Point(0, 3), new Point(7, 3)),
        };

        for (Line line : lines) {
            System.out.println("  analyze(" + line + ") -> " + analyzeLine(line));
        }
    }

    private static String analyzeLine(Line line) {
        // Nested deconstruction: extract start.x, start.y, end.x, end.y in one pattern
        return switch (line) {
            case Line(Point(int x1, int y1), Point(int x2, int y2)) when x1 == x2
                -> "vertical line at x=" + x1 + " (length " + Math.abs(y2 - y1) + ")";
            case Line(Point(int x1, int y1), Point(int x2, int y2)) when y1 == y2
                -> "horizontal line at y=" + y1 + " (length " + Math.abs(x2 - x1) + ")";
            case Line(Point(int x1, int y1), Point(int x2, int y2))
                -> "diagonal from (" + x1 + "," + y1 + ") to (" + x2 + "," + y2 + ")";
        };
    }

    // 3. Component patterns with var and _
    private static void demoComponentPatterns() {
        System.out.println("\n--- 3. Component Patterns (var, named) ---");

        Triangle[] triangles = {
            new Triangle(new Point(0, 0), new Point(4, 0), new Point(2, 3)),
            new Triangle(new Point(0, 0), new Point(0, 5), new Point(3, 0)),
            new Triangle(new Point(1, 1), new Point(1, 5), new Point(1, 3)),
        };

        for (Triangle t : triangles) {
            System.out.println("  classify(" + t + ") -> " + classifyTriangle(t));
        }
    }

    private static String classifyTriangle(Triangle t) {
        // Nested deconstruction: destructure each Point into its coordinates
        return switch (t) {
            case Triangle(Point(int ax, int ay), Point(int bx, int by), Point(int cx, int cy))
                when ax == bx && bx == cx
                    -> "degenerate: all points on vertical line x=" + ax;
            case Triangle(Point p1, Point p2, Point p3)
                when distance(p1, p2) == distance(p2, p3) && distance(p2, p3) == distance(p3, p1)
                    -> "equilateral";
            case Triangle(Point p1, Point p2, Point p3)
                when distance(p1, p2) == distance(p2, p3) || distance(p2, p3) == distance(p3, p1) || distance(p3, p1) == distance(p1, p2)
                    -> "isosceles";
            case Triangle(Point a, Point b, Point c)
                -> "scalene";
        };
    }

    private static double distance(Point a, Point b) {
        return Math.sqrt(Math.pow(a.x() - b.x(), 2) + Math.pow(a.y() - b.y(), 2));
    }

    // 4. Real-world example: processing results
    private static void demoRealWorldExample() {
        System.out.println("\n--- 4. Real-World: Person + Address Processing ---");

        Person[] people = {
            new Person("Alice", 30, new Address("123 Main St", "Springfield", "62701")),
            new Person("Bob", 17, new Address("456 Oak Ave", "Chicago", "60601")),
            new Person("Charlie", 25, new Address("789 Elm St", "Springfield", "62702")),
            new Person("Diana", 45, new Address("321 Pine Rd", "Portland", "97201")),
        };

        for (Person p : people) {
            System.out.println("  evaluate(" + p.name() + ") -> " + evaluatePerson(p));
        }
    }

    private static String evaluatePerson(Person p) {
        // Nested record deconstruction: Person(name, age, Address(street, city, zip))
        return switch (p) {
            case Person(String name, int age, Address(String s, String city, String z))
                when age < 18 && city.equals("Springfield")
                    -> name + ": minor in Springfield (parental consent needed)";
            case Person(String name, int age, Address(String s, String city, String z))
                when age < 18
                    -> name + ": minor (age " + age + ")";
            case Person(String name, int age, Address(String s, String city, String z))
                when city.equals("Springfield")
                    -> name + ": Springfield resident";
            case Person(String name, int age, Address addr)
                -> name + ": " + age + " years old, lives in " + addr.city();
        };
    }

    // 5. Generic records
    private static void demoGenericRecords() {
        System.out.println("\n--- 5. Generic Records in Patterns ---");

        Pair<String, Integer>[] results = new Pair[]{
            new Pair<>("success", 42),
            new Pair<>("error", null),
            new Pair<>("success", 0),
        };

        for (Pair<String, Integer> r : results) {
            System.out.println("  handle(" + r + ") -> " + handleResult(r));
        }
    }

    private static <T> String handleResult(Pair<String, T> result) {
        return switch (result) {
            case Pair(String status, Integer value) when "success".equals(status) && value > 0
                -> "OK: value=" + value;
            case Pair(String status, Integer value) when "success".equals(status)
                -> "OK: zero or null value";
            case Pair(String status, T value) when "error".equals(status)
                -> "ERROR occurred";
            case Pair(String status, T value)
                -> "Unknown status: " + status;
        };
    }
}
