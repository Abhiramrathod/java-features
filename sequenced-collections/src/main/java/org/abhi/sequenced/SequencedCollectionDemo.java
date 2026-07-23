package org.abhi.sequenced;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.LinkedList;
import java.util.SequencedCollection;
import java.util.SequencedSet;
import java.util.SequencedMap;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

/**
 * Comprehensive demonstration of Java 21 SequencedCollection API.
 *
 * SequencedCollection is a new interface introduced in Java 21 (JEP 431)
 * that represents a collection with a defined encounter order.
 * It provides uniform methods to access elements at both ends.
 *
 * Key methods:
 *   - getFirst() / getLast()       → retrieve ends without removal
 *   - addFirst(E) / addLast(E)     → insert at ends
 *   - removeFirst() / removeLast() → remove and return from ends
 *   - reversed()                   → returns a reverse-ordered视图
 *
 * Implementations: ArrayList, LinkedList, ArrayDeque, LinkedHashSet, etc.
 */
public class SequencedCollectionDemo {

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("  JAVA 21 SEQUENCED COLLECTION — COMPREHENSIVE DEMO");
        System.out.println("=".repeat(70));

        demoArrayList();
        demoLinkedList();
        demoArrayDeque();
        demoReversed();
        demoGetFirstLast();
        demoAddFirstAddLast();
        demoRemoveFirstRemoveLast();
        demoForEachWithReversed();
        demoEdgeCases();
    }

    // ────────────────────────────────────────────────────────────────────
    // 1. ArrayList as SequencedCollection
    // ────────────────────────────────────────────────────────────────────
    private static void demoArrayList() {
        System.out.println("\n--- 1. ArrayList as SequencedCollection ---");

        SequencedCollection<String> names = new ArrayList<>();
        names.add("Alice");
        names.add("Bob");
        names.add("Charlie");
        names.add("Diana");

        System.out.println("  Collection : " + names);
        System.out.println("  getFirst() : " + names.getFirst());
        System.out.println("  getLast()  : " + names.getLast());
        System.out.println("  reversed() : " + names.reversed());

        names.addFirst("Zara");
        names.addLast("Eve");

        System.out.println("\n  After addFirst(\"Zara\") and addLast(\"Eve\"):");
        System.out.println("  Collection : " + names);

        String removedFirst = names.removeFirst();
        String removedLast = names.removeLast();

        System.out.println("\n  removeFirst() → " + removedFirst);
        System.out.println("  removeLast()  → " + removedLast);
        System.out.println("  Collection    : " + names);
    }

    // ────────────────────────────────────────────────────────────────────
    // 2. LinkedList as SequencedCollection
    // ────────────────────────────────────────────────────────────────────
    private static void demoLinkedList() {
        System.out.println("\n--- 2. LinkedList as SequencedCollection ---");

        SequencedCollection<Integer> numbers = new LinkedList<>();
        numbers.add(10);
        numbers.add(20);
        numbers.add(30);

        System.out.println("  Collection : " + numbers);
        System.out.println("  getFirst() : " + numbers.getFirst());
        System.out.println("  getLast()  : " + numbers.getLast());

        numbers.addFirst(5);
        numbers.addLast(40);

        System.out.println("\n  After addFirst(5) and addLast(40):");
        System.out.println("  Collection : " + numbers);

        System.out.println("  reversed() : " + numbers.reversed());
    }

    // ────────────────────────────────────────────────────────────────────
    // 3. ArrayDeque as SequencedCollection
    // ────────────────────────────────────────────────────────────────────
    private static void demoArrayDeque() {
        System.out.println("\n--- 3. ArrayDeque as SequencedCollection ---");

        SequencedCollection<String> deque = new ArrayDeque<>();
        deque.add("Task-A");
        deque.add("Task-B");
        deque.add("Task-C");

        System.out.println("  Collection : " + deque);

        deque.addFirst("Task-PRIORITY");
        deque.addLast("Task-LOW");

        System.out.println("  After adding priority and low tasks:");
        System.out.println("  Collection : " + deque);
        System.out.println("  getFirst() : " + deque.getFirst());
        System.out.println("  getLast()  : " + deque.getLast());

        deque.removeFirst();
        deque.removeLast();
        System.out.println("  After removeFirst() & removeLast():");
        System.out.println("  Collection : " + deque);
    }

    // ────────────────────────────────────────────────────────────────────
    // 4. reversed() — Lazy View (not a copy!)
    // ────────────────────────────────────────────────────────────────────
    private static void demoReversed() {
        System.out.println("\n--- 4. reversed() — Lazy Reverse View ---");

        SequencedCollection<String> original = new ArrayList<>(List.of("A", "B", "C", "D", "E"));

        SequencedCollection<String> reversed = original.reversed();

        System.out.println("  Original  : " + original);
        System.out.println("  Reversed  : " + reversed);

        // Modifying the original affects the reversed view
        original.addLast("F");
        System.out.println("\n  After adding 'F' to original:");
        System.out.println("  Original  : " + original);
        System.out.println("  Reversed  : " + reversed);

        // Modifying through the reversed view affects the original
        reversed.addFirst("G");
        System.out.println("\n  After adding 'G' via reversed view:");
        System.out.println("  Original  : " + original);
        System.out.println("  Reversed  : " + reversed);
    }

    // ────────────────────────────────────────────────────────────────────
    // 5. getFirst() / getLast() — Unified API
    // ────────────────────────────────────────────────────────────────────
    private static void demoGetFirstLast() {
        System.out.println("\n--- 5. getFirst() / getLast() Unified API ---");

        // Before Java 21, each collection had its own way:
        //   LinkedList → getFirst() / getLast()
        //   ArrayDeque → getFirst() / getLast()
        //   ArrayList  → get(0) / get(size()-1)  ← No getFirst/getLast!

        SequencedCollection<String> arrayList = new ArrayList<>(List.of("X", "Y", "Z"));
        SequencedCollection<String> linkedList = new LinkedList<>(List.of("X", "Y", "Z"));
        SequencedCollection<String> arrayDeque = new ArrayDeque<>(List.of("X", "Y", "Z"));

        System.out.println("  ArrayList   → getFirst=" + arrayList.getFirst() + ", getLast=" + arrayList.getLast());
        System.out.println("  LinkedList  → getFirst=" + linkedList.getFirst() + ", getLast=" + linkedList.getLast());
        System.out.println("  ArrayDeque  → getFirst=" + arrayDeque.getFirst() + ", getLast=" + arrayDeque.getLast());
    }

    // ────────────────────────────────────────────────────────────────────
    // 6. addFirst() / addLast() — Insert at Ends
    // ────────────────────────────────────────────────────────────────────
    private static void demoAddFirstAddLast() {
        System.out.println("\n--- 6. addFirst() / addLast() ---");

        SequencedCollection<String> queue = new ArrayDeque<>();

        System.out.println("  Building a queue step by step:");
        for (String task : List.of("T1", "T2", "T3", "T4")) {
            queue.addLast(task);
            System.out.println("    addLast(\"" + task + "\") → " + queue);
        }

        System.out.println("\n  Inserting priority items at front:");
        queue.addFirst("PRIORITY-1");
        System.out.println("    addFirst(\"PRIORITY-1\") → " + queue);
        queue.addFirst("PRIORITY-2");
        System.out.println("    addFirst(\"PRIORITY-2\") → " + queue);
    }

    // ────────────────────────────────────────────────────────────────────
    // 7. removeFirst() / removeLast()
    // ────────────────────────────────────────────────────────────────────
    private static void demoRemoveFirstRemoveLast() {
        System.out.println("\n--- 7. removeFirst() / removeLast() ---");

        SequencedCollection<String> stack = new ArrayList<>(List.of("Bottom", "Middle", "Top"));

        System.out.println("  Stack: " + stack);

        while (!stack.isEmpty()) {
            String removed = stack.removeLast();
            System.out.println("  removeLast() → \"" + removed + "\"  |  remaining: " + stack);
        }

        System.out.println("  Stack is now empty.");
    }

    // ────────────────────────────────────────────────────────────────────
    // 8. Iterating with reversed() in for-each
    // ────────────────────────────────────────────────────────────────────
    private static void demoForEachWithReversed() {
        System.out.println("\n--- 8. for-each with reversed() ---");

        SequencedCollection<String> items = new ArrayList<>(List.of("1st", "2nd", "3rd", "4th", "5th"));

        System.out.print("  Forward : ");
        for (String s : items) {
            System.out.print(s + " ");
        }
        System.out.println();

        System.out.print("  Reversed: ");
        for (String s : items.reversed()) {
            System.out.print(s + " ");
        }
        System.out.println();
    }

    // ────────────────────────────────────────────────────────────────────
    // 9. Edge Cases & Throws
    // ────────────────────────────────────────────────────────────────────
    private static void demoEdgeCases() {
        System.out.println("\n--- 9. Edge Cases ---");

        SequencedCollection<String> empty = new ArrayList<>();

        System.out.println("  Empty collection: " + empty);
        System.out.println("  isEmpty()        : " + empty.isEmpty());

        try {
            empty.getFirst();
        } catch (java.util.NoSuchElementException e) {
            System.out.println("  getFirst() on empty → NoSuchElementException: " + e.getMessage());
        }

        try {
            empty.removeFirst();
        } catch (java.util.NoSuchElementException e) {
            System.out.println("  removeFirst() on empty → NoSuchElementException: " + e.getMessage());
        }

        // Null handling
        SequencedCollection<String> withNull = new ArrayList<>();
        withNull.add(null);
        withNull.add("Value");
        System.out.println("\n  Null-aware collection: " + withNull);
        System.out.println("  getFirst() → " + withNull.getFirst());
    }
}
