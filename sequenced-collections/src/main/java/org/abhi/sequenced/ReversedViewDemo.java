package org.abhi.sequenced;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedCollection;
import java.util.SequencedMap;
import java.util.SequencedSet;

/**
 * Demonstrates the reversed() view — a powerful lazy reverse-ordered view
 * that does NOT copy data and supports bidirectional mutations.
 *
 * Key points:
 *   - reversed() returns a VIEW, not a copy
 *   - Changes to the original are reflected in the view and vice versa
 *   - The reversed view is itself a SequencedCollection/SequencedSet/SequencedMap
 *   - reversed().reversed() returns the original object (identity)
 *   - The view is backed by the same underlying data structure
 */
public class ReversedViewDemo {

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  JAVA 21 reversed() VIEW DEMO");
        System.out.println("=".repeat(70));

        demoReversedIsView();
        demoBidirectionalMutations();
        demoReversedComposition();
        demoRealWorldUseCase();
    }

    // ────────────────────────────────────────────────────────────────────
    // 1. reversed() is a VIEW, not a copy
    // ────────────────────────────────────────────────────────────────────
    private static void demoReversedIsView() {
        System.out.println("\n--- 1. reversed() Is a View (Not a Copy) ---");

        SequencedCollection<String> original = new ArrayList<>(List.of("A", "B", "C"));
        SequencedCollection<String> reversed = original.reversed();

        System.out.println("  Original class: " + original.getClass().getSimpleName());
        System.out.println("  Reversed class: " + reversed.getClass().getSimpleName());
        System.out.println("  They are the same object? " + (original == reversed));
        System.out.println("  They share the same backing data? YES (view)");

        System.out.println("\n  original  = " + original);
        System.out.println("  reversed  = " + reversed);

        // Both see the same data
        original.add("D");
        System.out.println("\n  After original.add(\"D\"):");
        System.out.println("  original  = " + original);
        System.out.println("  reversed  = " + reversed);

        reversed.add("E");
        System.out.println("\n  After reversed.add(\"E\") (adds at 'last' of reversed = 'first' of original):");
        System.out.println("  original  = " + original);
        System.out.println("  reversed  = " + reversed);
    }

    // ────────────────────────────────────────────────────────────────────
    // 2. Bidirectional mutations
    // ────────────────────────────────────────────────────────────────────
    private static void demoBidirectionalMutations() {
        System.out.println("\n--- 2. Bidirectional Mutations ---");

        SequencedCollection<String> list = new ArrayList<>(List.of("1", "2", "3"));
        SequencedCollection<String> rev = list.reversed();

        System.out.println("  list = " + list);
        System.out.println("  rev  = " + rev);

        // addFirst on reversed → addLast on original
        System.out.println("\n  rev.addFirst(\"X\") → adds 'X' at first of rev (= last of list)");
        rev.addFirst("X");
        System.out.println("  list = " + list);
        System.out.println("  rev  = " + rev);

        // addLast on reversed → addFirst on original
        System.out.println("\n  rev.addLast(\"Y\") → adds 'Y' at last of rev (= first of list)");
        rev.addLast("Y");
        System.out.println("  list = " + list);
        System.out.println("  rev  = " + rev);

        // removeFirst on reversed → removeLast on original
        System.out.println("\n  rev.removeFirst() → removes from first of rev (= last of list)");
        String removed = rev.removeFirst();
        System.out.println("  removed = " + removed);
        System.out.println("  list = " + list);
        System.out.println("  rev  = " + rev);
    }

    // ────────────────────────────────────────────────────────────────────
    // 3. reversed().reversed() identity
    // ────────────────────────────────────────────────────────────────────
    private static void demoReversedComposition() {
        System.out.println("\n--- 3. reversed().reversed() Returns Original ---");

        SequencedCollection<String> original = new ArrayList<>(List.of("A", "B", "C"));
        SequencedCollection<String> rev1 = original.reversed();
        SequencedCollection<String> rev2 = rev1.reversed();

        System.out.println("  original          = " + original);
        System.out.println("  reversed()        = " + rev1);
        System.out.println("  reversed().reversed() = " + rev2);
        System.out.println("  original == rev2?      " + (original == rev2));
        System.out.println("  They are the SAME object.");

        // Works with SequencedSet too
        System.out.println("\n  --- Same behavior for SequencedSet ---");
        SequencedSet<String> set = new LinkedHashSet<>(List.of("X", "Y", "Z"));
        SequencedSet<String> setRev = set.reversed();
        SequencedSet<String> setRevRev = setRev.reversed();
        System.out.println("  set == setRevRev? " + (set == setRevRev));

        // Works with SequencedMap too
        System.out.println("\n  --- Same behavior for SequencedMap ---");
        SequencedMap<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        SequencedMap<String, Integer> mapRev = map.reversed();
        SequencedMap<String, Integer> mapRevRev = mapRev.reversed();
        System.out.println("  map == mapRevRev? " + (map == mapRevRev));
    }

    // ────────────────────────────────────────────────────────────────────
    // 4. Real-world use case: processing stack and queue with one list
    // ────────────────────────────────────────────────────────────────────
    private static void demoRealWorldUseCase() {
        System.out.println("\n--- 4. Real-World Use Case: LIFO + FIFO from One List ---");

        SequencedCollection<String> tasks = new ArrayList<>();

        // Producer adds tasks
        tasks.addLast("Task-1");
        tasks.addLast("Task-2");
        tasks.addLast("Task-3");
        tasks.addLast("Task-4");

        System.out.println("  Task list (FIFO order): " + tasks);

        // FIFO consumer (process from front)
        System.out.println("\n  FIFO Processing (removeFirst):");
        SequencedCollection<String> fifoView = tasks;
        while (!fifoView.isEmpty()) {
            System.out.println("    Processing: " + fifoView.removeFirst());
        }

        // Refill
        tasks.addAll(List.of("Task-1", "Task-2", "Task-3", "Task-4"));

        // LIFO consumer (process from back via reversed view)
        System.out.println("\n  LIFO Processing (removeFirst of reversed = removeLast of original):");
        SequencedCollection<String> lifoView = tasks.reversed();
        while (!lifoView.isEmpty()) {
            System.out.println("    Processing: " + lifoView.removeFirst());
        }

        System.out.println("  Remaining tasks: " + tasks);
    }
}
