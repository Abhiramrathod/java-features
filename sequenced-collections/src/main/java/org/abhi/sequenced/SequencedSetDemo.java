package org.abhi.sequenced;

import java.util.LinkedHashSet;
import java.util.SequencedSet;
import java.util.List;

/**
 * Demonstrates SequencedSet — a Set with a defined encounter order.
 *
 * SequencedSet extends both SequencedCollection and Set, providing:
 *   - All SequencedCollection methods (getFirst, addLast, reversed, etc.)
 *   - Set semantics (no duplicates)
 *   - reversed() returns another SequencedSet (not just a Collection)
 *
 * Primary implementation: LinkedHashSet
 */
public class SequencedSetDemo {

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  JAVA 21 SEQUENCED SET DEMO");
        System.out.println("=".repeat(70));

        demoBasicSequencedSet();
        demoNoDuplicatesWithOrder();
        demoReversedReturnsSequencedSet();
        demoSetOperationsWithOrder();
    }

    private static void demoBasicSequencedSet() {
        System.out.println("\n--- 1. Basic SequencedSet (LinkedHashSet) ---");

        SequencedSet<String> colors = new LinkedHashSet<>(List.of("Red", "Green", "Blue"));

        System.out.println("  Set       : " + colors);
        System.out.println("  getFirst(): " + colors.getFirst());
        System.out.println("  getLast() : " + colors.getLast());

        colors.addFirst("Yellow");
        colors.addLast("Purple");

        System.out.println("\n  After addFirst(\"Yellow\") and addLast(\"Purple\"):");
        System.out.println("  Set       : " + colors);
        System.out.println("  reversed(): " + colors.reversed());
    }

    private static void demoNoDuplicatesWithOrder() {
        System.out.println("\n--- 2. No Duplicates — Insertion Order Preserved ---");

        SequencedSet<String> fruits = new LinkedHashSet<>();

        String[] toAdd = {"Apple", "Banana", "Apple", "Cherry", "Banana", "Date"};
        for (String fruit : toAdd) {
            boolean added = fruits.add(fruit);
            System.out.println("  add(\"" + fruit + "\") → " + (added ? "ADDED" : "DUPLICATE (skipped)")
                    + "  |  Set: " + fruits);
        }

        System.out.println("\n  Final set (no duplicates, insertion order): " + fruits);
        System.out.println("  getFirst(): " + fruits.getFirst());
        System.out.println("  getLast() : " + fruits.getLast());
    }

    private static void demoReversedReturnsSequencedSet() {
        System.out.println("\n--- 3. reversed() Returns SequencedSet ---");

        SequencedSet<Integer> numbers = new LinkedHashSet<>(List.of(1, 2, 3, 4, 5));

        SequencedSet<Integer> reversed = numbers.reversed();

        System.out.println("  Original  (SequencedSet) : " + numbers);
        System.out.println("  Reversed  (SequencedSet) : " + reversed);
        System.out.println("  Reversed type: " + reversed.getClass().getSimpleName());

        // We can call SequencedSet-specific methods on reversed
        System.out.println("  reversed.getFirst(): " + reversed.getFirst());
        System.out.println("  reversed.getLast() : " + reversed.getLast());

        // reversed of reversed is the original (identity)
        SequencedSet<Integer> doubleReversed = reversed.reversed();
        System.out.println("\n  reversed().reversed() == original? " + (numbers == doubleReversed));
        System.out.println("  reversed().reversed() content: " + doubleReversed);
    }

    private static void demoSetOperationsWithOrder() {
        System.out.println("\n--- 4. Set Operations Preserving Order ---");

        SequencedSet<String> setA = new LinkedHashSet<>(List.of("A", "B", "C", "D"));
        SequencedSet<String> setB = new LinkedHashSet<>(List.of("C", "D", "E", "F"));

        System.out.println("  Set A: " + setA);
        System.out.println("  Set B: " + setB);

        // Union — addAll preserves encounter order of 'this'
        SequencedSet<String> union = new LinkedHashSet<>(setA);
        union.addAll(setB);
        System.out.println("\n  Union (A ∪ B)  : " + union);
        System.out.println("  First: " + union.getFirst() + ", Last: " + union.getLast());

        // Intersection — retainAll preserves encounter order of 'this'
        SequencedSet<String> intersection = new LinkedHashSet<>(setA);
        intersection.retainAll(setB);
        System.out.println("\n  Intersection (A ∩ B): " + intersection);

        // Difference — removeAll
        SequencedSet<String> difference = new LinkedHashSet<>(setA);
        difference.removeAll(setB);
        System.out.println("  Difference (A − B)  : " + difference);
    }
}
