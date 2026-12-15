---
stop: merge-two-sorted-lists
title: Merge two sorted lists
class: MergeTwoSortedLists
builds_on: linked-list
ideas: I-A0129
borrows:
status: draft
date: 2026-12-15
---

## The scene

The café now runs two tills, and each keeps the day's orders as a chain of linked records, one record pointing to the next, sorted by the time the order was taken. Today each till took 10,000 orders. At closing the manager wants one chain of all 20,000 orders, still in time order, for the end-of-day report, and the old till has little spare memory, so she would rather the records were relinked than copied into a new list.

## In hand

From Linked node you have records that each hold a name and a link to the next record, with `LinkedNode.chainOf` to build a chain and `LinkedNode.spelled` to read one out; changing a link moves a record without shifting anything. From Linked list you have `StopLinkedList.withoutRepeats`, which drops neighbouring repeats from a chain. Times written with the same number of digits sort correctly as text.

## First try

Copy every record from both chains into one row, sort the row by picking the earliest time each time, and build a new chain from the sorted row. It gives the right report: every order once, in time order.

## The wall

The sort ignores the one thing we were given: each chain is already in order. Picking the earliest each time made 199,990,000 comparisons for the 20,000 orders. The copy also needs room for 20,000 more records, which the old till does not have.

## The turn

The earliest order of all is at the front of one of the two chains, because each chain starts with its own earliest. Compare the two front records, take the earlier one, and link it on behind the last record you took. Now the chain you took it from has a new front, and the same question comes again. When one chain runs out, everything left on the other is already later than all you have taken and already in order, so link it on whole and stop.

Each comparison places one record, so the merge makes at most 19,999 comparisons, and it moves no record at all: it only changes links, using a placeholder record at the start so the first link needs no special case. Said the recursive way, the merge of two chains is the earlier front record followed by the merge of everything that is left.

## The tool

```java
public class MergeTwoSortedLists {
    public static long compares;

    // A time in seconds written with five digits, so that earlier times also come first as text.
    public static String stamp(int seconds, String what) {
        String s = "" + seconds;
        while (s.length() < 5) s = "0" + s;
        return s + " " + what;
    }

    // The first try: copy both chains into one row, sort the row by picking the earliest each time, and build a
    // new chain from it.
    public static LinkedNode.Node mergeByCopying(LinkedNode.Node a, LinkedNode.Node b) {
        int n = 0;
        for (LinkedNode.Node p = a; p != null; p = p.next) n++;
        for (LinkedNode.Node p = b; p != null; p = p.next) n++;
        String[] row = new String[n];
        int k = 0;
        for (LinkedNode.Node p = a; p != null; p = p.next) row[k++] = p.name;
        for (LinkedNode.Node p = b; p != null; p = p.next) row[k++] = p.name;
        for (int i = 0; i < n; i++) {
            int first = i;
            for (int j = i + 1; j < n; j++) { compares++; if (row[j].compareTo(row[first]) < 0) first = j; }
            String t = row[i]; row[i] = row[first]; row[first] = t;
        }
        return LinkedNode.chainOf(row);
    }

    // Take the earlier of the two front records, link it on behind the last one taken, and move that chain on.
    // When one chain runs out, the rest of the other is already in order: link it on whole.
    public static LinkedNode.Node merge(LinkedNode.Node a, LinkedNode.Node b) {
        LinkedNode.Node start = new LinkedNode.Node("", null), last = start;
        while (a != null && b != null) {
            compares++;
            if (a.name.compareTo(b.name) <= 0) { last.next = a; a = a.next; }
            else { last.next = b; b = b.next; }
            last = last.next;
        }
        last.next = a != null ? a : b;
        return start.next;
    }

    // The same merge said the recursive way: the earlier front record, followed by the merge of the rest.
    public static LinkedNode.Node mergeRecursively(LinkedNode.Node a, LinkedNode.Node b) {
        if (a == null) return b;
        if (b == null) return a;
        compares++;
        if (a.name.compareTo(b.name) <= 0) { a.next = mergeRecursively(a.next, b); return a; }
        b.next = mergeRecursively(a, b.next);
        return b;
    }

    // Merge, then drop records that appear on both tills.
    public static LinkedNode.Node mergeWithoutRepeats(LinkedNode.Node a, LinkedNode.Node b) {
        return StopLinkedList.withoutRepeats(merge(a, b));
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert LinkedNode.spelled(merge(LinkedNode.chainOf(new String[]{"1", "2", "4"}), LinkedNode.chainOf(new String[]{"1", "3", "4"}))).equals(
               LinkedNode.spelled(LinkedNode.chainOf(new String[]{"1", "1", "2", "3", "4", "4"})));
        assert merge(null, null) == null && merge(null, LinkedNode.chainOf(new String[]{"0"})).name.equals("0");
        LinkedNode.Node r = mergeRecursively(LinkedNode.chainOf(new String[]{"a", "c"}), LinkedNode.chainOf(new String[]{"b", "d", "e"}));
        assert LinkedNode.spelled(r).equals(LinkedNode.spelled(LinkedNode.chainOf(new String[]{"a", "b", "c", "d", "e"})));
        LinkedNode.Node copied = mergeByCopying(LinkedNode.chainOf(new String[]{"b", "d"}), LinkedNode.chainOf(new String[]{"a", "c"}));
        assert LinkedNode.spelled(copied).equals(LinkedNode.spelled(LinkedNode.chainOf(new String[]{"a", "b", "c", "d"})));
        LinkedNode.Node once = mergeWithoutRepeats(LinkedNode.chainOf(new String[]{"a", "b"}), LinkedNode.chainOf(new String[]{"b", "c"}));
        assert LinkedNode.spelled(once).equals(LinkedNode.spelled(LinkedNode.chainOf(new String[]{"a", "b", "c"})));
        assert stamp(75, "latte").equals("00075 latte") && stamp(75, "x").compareTo(stamp(600, "x")) < 0;
    }

    public static void main(String[] args) {
        selfCheck();
        int n = 10_000;
        String[] one = new String[n], two = new String[n];
        for (int i = 0; i < n; i++) { one[i] = stamp(3 * i, "till one"); two[i] = stamp(3 * i + 1, "till two"); }
        compares = 0;
        LinkedNode.Node slow = mergeByCopying(LinkedNode.chainOf(one), LinkedNode.chainOf(two));
        long copying = compares;
        compares = 0;
        LinkedNode.Node fast = merge(LinkedNode.chainOf(one), LinkedNode.chainOf(two));
        boolean same = true;
        for (LinkedNode.Node p = slow, q = fast; p != null || q != null; p = p.next, q = q.next)
            if (p == null || q == null || !p.name.equals(q.name)) { same = false; break; }
        System.out.println("two tills of " + n + " orders: copying and sorting " + copying + " compares, merging " + compares + "; same chain " + same);
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| A time that sorts as text | new | `MergeTwoSortedLists.stamp` |
| The first try: copy, sort and rebuild | new | `MergeTwoSortedLists.mergeByCopying` |
| Build a chain from a row of names | linked-node | `LinkedNode.chainOf` |
| Read a chain out | linked-node | `LinkedNode.spelled` |
| Take the earlier front record and relink | new | `MergeTwoSortedLists.merge` |
| The earlier front, then merge the rest | new | `MergeTwoSortedLists.mergeRecursively` |
| Drop neighbouring repeats | linked-list | `StopLinkedList.withoutRepeats` |
| Merge without the repeats | new | `MergeTwoSortedLists.mergeWithoutRepeats` |

## What it costs

At most one comparison per record, less one: 19,999 for 20,000 orders, against 199,990,000 for copying and sorting. No new records, only one placeholder; every record is relinked once. The recursive form makes the same comparisons, but its calls stack up as deep as the merged chain is long, so the loop is the safer choice for long chains.

## Where it came from

Merging two sorted sequences is the step that gives merge sort its name, described by John von Neumann in 1945, and merging sorted runs was how files on tape were sorted in early computing [label: documented] [src: Wikipedia, Merge algorithm]. Using a placeholder record at the start of a chain, often called a dummy or sentinel node, is a common programmer's habit [label: folklore].

## Unlocked

- LC 21 Merge Two Sorted Lists · anchor
- LC 1634 Add Two Polynomials Represented as Linked Lists · constraint

## The hook

The next morning the merged chain will not print: the report program runs and runs. A faulty link somewhere points back to an earlier record, so following the chain goes round a loop forever. Marking every visited record would need a box for each one, and the old till has no room. Can two walkers moving along the chain at different speeds tell you there is a loop, using nothing but their two places?
