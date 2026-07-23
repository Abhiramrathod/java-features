package org.abhi.pattern.switchpm.sealed;

/**
 * Demonstrates pattern matching with sealed classes in Java 21.
 *
 * Sealed classes restrict which classes can extend them.
 * Combined with pattern matching switch, the compiler can:
 *   - Verify exhaustiveness (no default needed)
 *   - Warn about dominance issues
 *   - Enable precise type narrowing in each case
 */
public class SealedClassPatternsDemo {

    // ── Sealed hierarchy: Payment ──
    public sealed interface Payment permits CreditCard, DebitCard, BankTransfer, UPI {}
    public record CreditCard(String number, String holder, int expiryMonth, int expiryYear) implements Payment {}
    public record DebitCard(String number, String bank) implements Payment {}
    public record BankTransfer(String accountNumber, String bankCode, double amount) implements Payment {}
    public record UPI(String vpa, double amount) implements Payment {}

    // ── Sealed hierarchy: Shape ──
    public sealed interface Shape permits Circle, Rectangle, Triangle, Compound {}
    public record Circle(double radius) implements Shape {}
    public record Rectangle(double width, double height) implements Shape {}
    public record Triangle(double base, double height) implements Shape {}
    public record Compound(Shape outer, Shape inner) implements Shape {}

    // ── Sealed hierarchy: Expr ──
    public sealed interface Expr permits Const, Add, Mul, Neg {}
    public record Const(double value) implements Expr {}
    public record Add(Expr left, Expr right) implements Expr {}
    public record Mul(Expr left, Expr right) implements Expr {}
    public record Neg(Expr operand) implements Expr {}

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  JAVA 21 PATTERN MATCHING - SEALED CLASSES");
        System.out.println("=".repeat(70));

        demoExhaustiveSwitch();
        demoPaymentProcessing();
        demoNestedSealed();
        demoExpressionEvaluator();
    }

    // 1. Exhaustive switch — no default needed
    private static void demoExhaustiveSwitch() {
        System.out.println("\n--- 1. Exhaustive Switch - No Default Needed ---");
        Shape[] shapes = {
            new Circle(5.0),
            new Rectangle(4.0, 6.0),
            new Triangle(3.0, 8.0),
        };
        for (Shape s : shapes) {
            System.out.println("  describe(" + simpleName(s) + ") -> " + describeShape(s));
        }
        System.out.println("  (Compiler verifies all sealed permits are covered)");
    }

    private static String simpleName(Object obj) {
        return obj.getClass().getSimpleName();
    }

    private static String describeShape(Shape shape) {
        // Exhaustive: all 4 permits are covered, no default needed
        return switch (shape) {
            case Circle c    -> "Circle with radius " + c.radius();
            case Rectangle r -> "Rectangle " + r.width() + "x" + r.height();
            case Triangle t  -> "Triangle with base " + t.base() + " and height " + t.height();
            case Compound c  -> "Compound shape (outer + inner)";
        };
    }

    // 2. Payment processing with sealed patterns
    private static void demoPaymentProcessing() {
        System.out.println("\n--- 2. Payment Processing - Sealed Patterns ---");
        Payment[] payments = {
            new CreditCard("4111-xxxx-xxxx-1234", "Alice", 12, 2026),
            new DebitCard("5222-xxxx-xxxx-5678", "Chase"),
            new BankTransfer("0012345678", "BOA", 1500.00),
            new UPI("alice@upi", 250.00),
        };
        for (Payment p : payments) {
            System.out.println("  process(" + paymentType(p) + ") -> " + processPayment(p));
        }
    }

    private static String paymentType(Payment p) {
        return switch (p) {
            case CreditCard cc   -> "CreditCard";
            case DebitCard dc    -> "DebitCard";
            case BankTransfer bt -> "BankTransfer";
            case UPI upi         -> "UPI";
        };
    }

    private static String processPayment(Payment payment) {
        return switch (payment) {
            case CreditCard cc when cc.expiryYear() < 2025
                -> "REJECTED: expired card (exp: " + cc.expiryMonth() + "/" + cc.expiryYear() + ")";
            case CreditCard cc
                -> "Credit card charged: " + cc.holder() + " (card ending " + cc.number().substring(cc.number().length() - 4) + ")";
            case DebitCard dc
                -> "Debit card charged from " + dc.bank();
            case BankTransfer bt when bt.amount() > 10000
                -> "Large transfer from " + bt.bankCode() + ": $" + bt.amount() + " (needs approval)";
            case BankTransfer bt
                -> "Bank transfer: $" + bt.amount() + " from " + bt.bankCode();
            case UPI upi
                -> "UPI payment via " + upi.vpa() + ": $" + upi.amount();
        };
    }

    // 3. Nested sealed classes
    private static void demoNestedSealed() {
        System.out.println("\n--- 3. Nested Sealed Classes ---");
        Shape nested = new Compound(new Circle(3.0), new Rectangle(2.0, 4.0));
        System.out.println("  area(Compound) -> " + String.format("%.2f", computeArea(nested)));

        Shape circle = new Circle(10.0);
        System.out.println("  area(Circle)   -> " + String.format("%.2f", computeArea(circle)));
    }

    private static double computeArea(Shape shape) {
        return switch (shape) {
            case Circle c    -> Math.PI * c.radius() * c.radius();
            case Rectangle r -> r.width() * r.height();
            case Triangle t  -> 0.5 * t.base() * t.height();
            case Compound c  -> computeArea(c.outer()) + computeArea(c.inner());
        };
    }

    // 4. Expression evaluator
    private static void demoExpressionEvaluator() {
        System.out.println("\n--- 4. Expression Evaluator - Recursive Sealed Patterns ---");
        Expr expr1 = new Add(new Const(2), new Const(3));
        Expr expr2 = new Mul(new Add(new Const(2), new Const(3)), new Const(4));
        Expr expr3 = new Neg(new Const(5));
        Expr expr4 = new Mul(new Neg(new Const(2)), new Add(new Const(3), new Const(4)));

        System.out.println("  eval(2 + 3)           = " + eval(expr1));
        System.out.println("  eval((2 + 3) * 4)     = " + eval(expr2));
        System.out.println("  eval(-5)              = " + eval(expr3));
        System.out.println("  eval(-2 * (3 + 4))    = " + eval(expr4));
    }

    private static double eval(Expr expr) {
        return switch (expr) {
            case Const c -> c.value();
            case Add a   -> eval(a.left()) + eval(a.right());
            case Mul m   -> eval(m.left()) * eval(m.right());
            case Neg n   -> -eval(n.operand());
        };
    }
}
