package org.abhi.sequenced;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SequencedMap;
import java.util.SequencedSet;

/**
 * Demonstrates SequencedMap — a Map with a defined encounter order.
 *
 * SequencedMap extends Map and provides:
 *   - firstEntry() / lastEntry()           → access ends without removal
 *   - pollFirstEntry() / pollLastEntry()   → remove and return from ends
 *   - putFirst(K, V) / putLast(K, V)       → insert at ends
 *   - reversed()                           → returns a SequencedMap view
 *   - keySet(), values(), entrySet()        → all return SequencedCollection
 *   - navigableKeySet()                    → returns NavigableSet
 *
 * Primary implementation: LinkedHashMap
 */
public class SequencedMapDemo {

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  JAVA 21 SEQUENCED MAP DEMO");
        System.out.println("=".repeat(70));

        demoBasicSequencedMap();
        demoPutFirstPutLast();
        demoFirstLastEntry();
        demoPollFirstLastEntry();
        demoReversedMap();
        demoSequencedKeySetAndValues();
    }

    private static void demoBasicSequencedMap() {
        System.out.println("\n--- 1. Basic SequencedMap (LinkedHashMap) ---");

        SequencedMap<String, Integer> scores = new LinkedHashMap<>();
        scores.put("Alice", 95);
        scores.put("Bob", 87);
        scores.put("Charlie", 92);

        System.out.println("  Map          : " + scores);
        System.out.println("  firstEntry() : " + scores.firstEntry());
        System.out.println("  lastEntry()  : " + scores.lastEntry());
    }

    private static void demoPutFirstPutLast() {
        System.out.println("\n--- 2. putFirst() / putLast() ---");

        SequencedMap<Integer, String> timeline = new LinkedHashMap<>();
        timeline.put(2, "Event-B");
        timeline.put(3, "Event-C");

        System.out.println("  Initial map: " + timeline);

        timeline.putFirst(1, "Event-A");
        timeline.putLast(4, "Event-D");

        System.out.println("  After putFirst(1, \"Event-A\") and putLast(4, \"Event-D\"):");
        System.out.println("  Map: " + timeline);

        // putFirst with existing key — moves it to the first position
        System.out.println("\n  --- putFirst with existing key (moves to first) ---");
        timeline.putFirst(3, "Event-C-UPDATED");
        System.out.println("  After putFirst(3, ...) : " + timeline);
        System.out.println("  firstEntry(): " + timeline.firstEntry());
    }

    private static void demoFirstLastEntry() {
        System.out.println("\n--- 3. firstEntry() / lastEntry() ---");

        LinkedHashMap<String, String> config = new LinkedHashMap<>();
        config.put("db.host", "localhost");
        config.put("db.port", "5432");
        config.put("db.name", "mydb");
        config.put("cache.ttl", "300");

        System.out.println("  Config map: " + config);
        System.out.println("  firstEntry(): " + config.firstEntry());
        System.out.println("  lastEntry() : " + config.lastEntry());
    }

    private static void demoPollFirstLastEntry() {
        System.out.println("\n--- 4. pollFirstEntry() / pollLastEntry() ---");

        SequencedMap<String, Double> prices = new LinkedHashMap<>();
        prices.put("AAPL", 178.50);
        prices.put("GOOGL", 141.20);
        prices.put("MSFT", 378.90);
        prices.put("AMZN", 185.30);

        System.out.println("  Prices: " + prices);

        Map.Entry<String, Double> polledFirst = prices.pollFirstEntry();
        System.out.println("  pollFirstEntry() → " + polledFirst);
        System.out.println("  Remaining: " + prices);

        Map.Entry<String, Double> polledLast = prices.pollLastEntry();
        System.out.println("  pollLastEntry()  → " + polledLast);
        System.out.println("  Remaining: " + prices);
    }

    private static void demoReversedMap() {
        System.out.println("\n--- 5. reversed() — Lazy Reverse View of Map ---");

        SequencedMap<Integer, String> original = new LinkedHashMap<>();
        original.put(1, "First");
        original.put(2, "Second");
        original.put(3, "Third");

        SequencedMap<Integer, String> reversed = original.reversed();

        System.out.println("  Original : " + original);
        System.out.println("  Reversed : " + reversed);
        System.out.println("  Reversed type: " + reversed.getClass().getSimpleName());

        System.out.println("\n  Iterating reversed map:");
        for (var entry : reversed.entrySet()) {
            System.out.println("    " + entry.getKey() + " → " + entry.getValue());
        }

        // Mutations propagate both ways
        reversed.putLast(0, "Zero");
        System.out.println("\n  After reversed.putLast(0, \"Zero\"):");
        System.out.println("  Original : " + original);
        System.out.println("  Reversed : " + reversed);
    }

    private static void demoSequencedKeySetAndValues() {
        System.out.println("\n--- 6. Sequenced Key Set & Values ---");

        SequencedMap<String, Integer> map = new LinkedHashMap<>();
        map.put("delta", 4);
        map.put("alpha", 1);
        map.put("charlie", 3);
        map.put("bravo", 2);

        // sequencedKeySet() returns SequencedSet
        SequencedSet<String> keys = map.sequencedKeySet();
        System.out.println("  sequencedKeySet() (SequencedSet) : " + keys);
        System.out.println("  sequencedKeySet().getFirst()     : " + keys.getFirst());
        System.out.println("  sequencedKeySet().reversed()     : " + keys.reversed());

        // sequencedValues() returns SequencedCollection
        var vals = map.sequencedValues();
        System.out.println("\n  sequencedValues() (SequencedCollection): " + vals);
        System.out.println("  sequencedValues().getFirst()           : " + vals.getFirst());
        System.out.println("  sequencedValues().reversed()           : " + vals.reversed());

        // sequencedEntrySet() returns SequencedSet
        var entries = map.sequencedEntrySet();
        System.out.println("\n  sequencedEntrySet() (SequencedSet): " + entries);
        System.out.println("  sequencedEntrySet().reversed()    : " + entries.reversed());
    }
}
