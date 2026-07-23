package org.abhi.records;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Real-world use cases for Java Records.
 */
public class RecordUseCasesDemo {

    // ── 1. API Response DTO ──
    public record ApiResponse<T>(boolean success, T data, String error, long timestamp) {
        public static <T> ApiResponse<T> ok(T data) {
            return new ApiResponse<>(true, data, null, System.currentTimeMillis());
        }

        public static <T> ApiResponse<T> error(String error) {
            return new ApiResponse<>(false, null, error, System.currentTimeMillis());
        }
    }

    // ── 2. Value Object ──
    public record Money(double amount, String currency) {
        public Money {
            if (amount < 0) throw new IllegalArgumentException("Amount cannot be negative");
            if (currency == null || currency.length() != 3)
                throw new IllegalArgumentException("Invalid currency: " + currency);
        }

        public Money add(Money other) {
            if (!this.currency.equals(other.currency))
                throw new IllegalArgumentException("Currency mismatch");
            return new Money(this.amount + other.amount, this.currency);
        }

        public Money multiply(double factor) {
            return new Money(this.amount * factor, this.currency);
        }
    }

    // ── 3. Builder Pattern with Records ──
    public record HttpRequest(
        String method,
        String url,
        Map<String, String> headers,
        String body,
        int timeoutMs
    ) {
        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private String method = "GET";
            private String url = "";
            private Map<String, String> headers = Map.of();
            private String body = "";
            private int timeoutMs = 30000;

            public Builder method(String m) { this.method = m; return this; }
            public Builder url(String u) { this.url = u; return this; }
            public Builder headers(Map<String, String> h) { this.headers = h; return this; }
            public Builder body(String b) { this.body = b; return this; }
            public Builder timeout(int ms) { this.timeoutMs = ms; return this; }
            public HttpRequest build() {
                return new HttpRequest(method, url, headers, body, timeoutMs);
            }
        }
    }

    // ── 4. Stream Collector Result ──
    public record Statistics(double min, double max, double avg, long count) {
        public static Statistics from(List<Double> values) {
            if (values.isEmpty()) throw new IllegalArgumentException("Empty list");
            double min = Double.MAX_VALUE, max = Double.MIN_VALUE, sum = 0;
            for (double v : values) {
                min = Math.min(min, v);
                max = Math.max(max, v);
                sum += v;
            }
            return new Statistics(min, max, sum / values.size(), values.size());
        }
    }

    // ── 5. Cache Entry ──
    public record CacheEntry<T>(T value, long createdAt, long ttlMs) {
        public boolean isExpired() {
            return System.currentTimeMillis() - createdAt > ttlMs;
        }

        public static <T> CacheEntry<T> of(T value, long ttlMs) {
            return new CacheEntry<>(value, System.currentTimeMillis(), ttlMs);
        }
    }

    // ── 6. Tree Node ──
    public record TreeNode<T>(T value, List<TreeNode<T>> children) {
        public boolean isLeaf() {
            return children.isEmpty();
        }

        public int depth() {
            if (isLeaf()) return 1;
            return 1 + children.stream().mapToInt(TreeNode::depth).max().orElse(0);
        }

        public void print(String indent) {
            System.out.println(indent + value);
            for (var child : children) {
                child.print(indent + "  ");
            }
        }
    }

    // ── 7. Pair / Tuple ──
    public record Pair<A, B>(A first, B second) {
        public static <A, B> Pair<A, B> of(A first, B second) {
            return new Pair<>(first, second);
        }
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  JAVA RECORDS - REAL-WORLD USE CASES");
        System.out.println("=".repeat(70));

        demoApiResponse();
        demoValueObject();
        demoBuilder();
        demoStatistics();
        demoCacheEntry();
        demoTreeNode();
        demoPairAsTuple();
    }

    private static void demoApiResponse() {
        System.out.println("\n--- 1. API Response DTO ---");
        ApiResponse<List<String>> success = ApiResponse.ok(List.of("item1", "item2"));
        ApiResponse<String> error = ApiResponse.error("Not found");

        System.out.println("  Success: " + success);
        System.out.println("  Error  : " + error);
        System.out.println("  Data   : " + success.data());
    }

    private static void demoValueObject() {
        System.out.println("\n--- 2. Value Object (Money) ---");
        Money price = new Money(29.99, "USD");
        Money tax = new Money(2.40, "USD");
        Money total = price.add(tax);
        Money doubled = price.multiply(2);

        System.out.println("  Price : " + price);
        System.out.println("  Tax   : " + tax);
        System.out.println("  Total : " + total);
        System.out.println("  Doubled: " + doubled);
    }

    private static void demoBuilder() {
        System.out.println("\n--- 3. Builder Pattern ---");
        HttpRequest req = HttpRequest.builder()
            .method("POST")
            .url("https://api.example.com/data")
            .body("{\"key\": \"value\"}")
            .timeout(5000)
            .build();

        System.out.println("  Request: " + req.method() + " " + req.url());
        System.out.println("  Body   : " + req.body());
        System.out.println("  Timeout: " + req.timeoutMs() + "ms");
    }

    private static void demoStatistics() {
        System.out.println("\n--- 4. Statistics from Stream ---");
        List<Double> scores = List.of(85.0, 92.0, 78.0, 95.0, 88.0);
        Statistics stats = Statistics.from(scores);
        System.out.println("  Scores: " + scores);
        System.out.println("  Stats : min=" + stats.min() + " max=" + stats.max()
            + " avg=" + String.format("%.1f", stats.avg()) + " count=" + stats.count());
    }

    private static void demoCacheEntry() {
        System.out.println("\n--- 5. Cache Entry ---");
        CacheEntry<String> fresh = CacheEntry.of("data", 60000);
        CacheEntry<String> expired = new CacheEntry<>("old", System.currentTimeMillis() - 100000, 5000);

        System.out.println("  Fresh  : value=" + fresh.value() + " expired=" + fresh.isExpired());
        System.out.println("  Expired: value=" + expired.value() + " expired=" + expired.isExpired());
    }

    private static void demoTreeNode() {
        System.out.println("\n--- 6. Tree Node ---");
        var tree = new TreeNode<>("root", List.of(
            new TreeNode<>("child1", List.of(
                new TreeNode<>("leaf1", List.of()),
                new TreeNode<>("leaf2", List.of())
            )),
            new TreeNode<>("child2", List.of()),
            new TreeNode<>("child3", List.of(
                new TreeNode<>("leaf3", List.of())
            ))
        ));
        System.out.println("  Tree (depth=" + tree.depth() + "):");
        tree.print("    ");
    }

    private static void demoPairAsTuple() {
        System.out.println("\n--- 7. Pair as Tuple ---");
        Pair<String, Integer> nameScore = Pair.of("Alice", 95);
        Pair<String, Integer> bobScore = Pair.of("Bob", 87);

        System.out.println("  " + nameScore.first() + " scored " + nameScore.second());
        System.out.println("  " + bobScore.first() + " scored " + bobScore.second());

        // Use in streams
        var result = List.of(nameScore, bobScore, Pair.of("Charlie", 92))
            .stream()
            .filter(p -> p.second() >= 90)
            .map(p -> p.first())
            .collect(Collectors.joining(", "));
        System.out.println("  Students with 90+: " + result);
    }
}
