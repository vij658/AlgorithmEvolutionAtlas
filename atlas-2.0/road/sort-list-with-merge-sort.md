---
stop: sort-list-with-merge-sort
title: Sort list with merge sort
class: SortListWithMergeSort
builds_on: recursion reverse-list-iteratively merge-two-sorted-lists
ideas: I-A0131
borrows:
status: draft
date: 2026-12-15
---

## The scene

The volunteers' sign-up sheet lives in the old system as a chain: each record holds a surname and points to the next record, in the order people signed up. There are 200,000 of them. The coordinator wants the chain in order of surname for the printed list, and the old system can only follow links from the front; it cannot jump to the hundred-thousandth record without walking there. The surnames here are seven letters each, from *aaaaxil* to *zzzyttx* once sorted.


## In hand

From Recursion we have merge sort on a row: sort each half the same way, then merge the two sorted halves, and the reason it is fast: about log2 n levels of halving, each level touching every item once. From Merge two sorted lists we have `MergeTwoSortedLists.merge`, which joins two sorted chains by relinking, without copying a record. From Reverse list iteratively we have the slow and fast walkers that find a chain's middle in one walk.


## First try

Build the sorted chain one record at a time. Take each record from the sign-up chain, walk the sorted chain from its front to the right place, and link the record in there. Relinking is cheap; nothing is copied.


## The wall

The walk to the right place is the trouble: halfway along the sorted chain on average, and the sorted chain keeps growing. Sorting the first 10,000 sign-ups this way compares 24,996,638 names. For all 200,000 it would be about 400 times as many, some ten billion. The merge sort of Recursion would be quick, but it cuts a row in half by place number, and a chain has none.


## The turn

Merge sort needs only two things: a way to cut the work in half, and a way to merge two sorted halves. A chain has both. Cut it with two walkers: a slow one moving one link a round and a fast one two, the fast starting one link ahead. When the fast walker runs off the end, the slow one stands on the last record of the first half; unhook the link after it, and there are two chains of half the length. Sort each the same way, down to chains of one record, which are already sorted. Then merge the two sorted chains by relinking, as Merge two sorted lists does.

Each level of halving walks the chains once to cut them and merges them once, and there are about 18 levels for 200,000 records. Sorting the first 10,000 now takes 179,543 steps instead of 24,996,638, and all 200,000 take 4,880,520, names compared and links walked together. No record is copied and nothing beyond the chain is kept, apart from the stack of halves waiting to be merged.


## The tool

```java
public class SortListWithMergeSort {
    public static long steps;                            // names compared or links walked

    // The sign-up chain: n surnames, seven letters each, in the order people signed up, from a fixed rule.
    public static LinkedNode.Node signUps(int n) {
        String[] names = new String[n];
        long x = 5;
        for (int i = 0; i < n; i++) {
            StringBuilder b = new StringBuilder();
            for (int c = 0; c < 7; c++) { x = x * 48_271 % 2_147_483_647; b.append((char) ('a' + x % 26)); }
            names[i] = b.toString();
        }
        return LinkedNode.chainOf(names);
    }

    // The first try: build a sorted chain by taking each record and walking the sorted chain to its place.
    public static LinkedNode.Node sortByInserting(LinkedNode.Node head) {
        LinkedNode.Node start = new LinkedNode.Node("", null);
        while (head != null) {
            LinkedNode.Node next = head.next, at = start;
            while (at.next != null && at.next.name.compareTo(head.name) <= 0) { steps++; at = at.next; }
            head.next = at.next;
            at.next = head;
            head = next;
        }
        return start.next;
    }

    // Cut a chain after its first half: a slow walker one link a round, a fast one two, starting one link ahead.
    // When the fast walker runs out, the slow one is at the end of the first half. Returns the second half.
    public static LinkedNode.Node cutInHalf(LinkedNode.Node head) {
        LinkedNode.Node slow = head, fast = head.next;
        while (fast != null && fast.next != null) { steps++; slow = slow.next; fast = fast.next.next; }
        LinkedNode.Node second = slow.next;
        slow.next = null;
        return second;
    }

    // The turn: merge sort on the chain itself. Cut it in two, sort each half the same way, merge the two chains.
    public static LinkedNode.Node sort(LinkedNode.Node head) {
        if (head == null || head.next == null) return head;
        LinkedNode.Node second = cutInHalf(head);
        return MergeTwoSortedLists.merge(sort(head), sort(second));
    }

    public static boolean inOrder(LinkedNode.Node head) {
        for (; head != null && head.next != null; head = head.next) if (head.name.compareTo(head.next.name) > 0) return false;
        return true;
    }

    public static int length(LinkedNode.Node head) {
        int n = 0;
        for (; head != null; head = head.next) n++;
        return n;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        LinkedNode.Node t = sort(LinkedNode.chainOf(new String[]{"d", "b", "a", "c"}));
        assert LinkedNode.spelled(t).equals(LinkedNode.spelled(LinkedNode.chainOf(new String[]{"a", "b", "c", "d"})));
        assert sort(null) == null && sort(LinkedNode.chainOf(new String[]{"z"})).name.equals("z");
        steps = 0;
        LinkedNode.Node small = sortByInserting(signUps(10_000));
        long inserting = steps;
        steps = 0; MergeTwoSortedLists.compares = 0;
        LinkedNode.Node small2 = sort(signUps(10_000));
        long merging10 = steps + MergeTwoSortedLists.compares;
        assert LinkedNode.spelled(small).equals(LinkedNode.spelled(small2));
        steps = 0; MergeTwoSortedLists.compares = 0;
        LinkedNode.Node all = sort(signUps(200_000));
        long merging = steps + MergeTwoSortedLists.compares;
        assert inserting == 24_996_638L && merging10 == 179_543 && merging == 4_880_520L;
        assert length(all) == 200_000 && inOrder(all) && all.name.equals("aaaaxil") && LinkedNode.nodeAt(all, 199_999).name.equals("zzzyttx");
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The sign-up chain | new | `SortListWithMergeSort.signUps` |
| A chain from a list of names | linked-node | `LinkedNode.chainOf` |
| The first try: insert each record in a sorted chain | new | `SortListWithMergeSort.sortByInserting` |
| Cut a chain after its first half, slow and fast | new | `SortListWithMergeSort.cutInHalf` |
| Sort each half, then merge | new | `SortListWithMergeSort.sort` |
| Merge two sorted chains by relinking | merge-two-sorted-lists | `MergeTwoSortedLists.merge` |
| Is the chain in order? | new | `SortListWithMergeSort.inOrder` |
| How many records | new | `SortListWithMergeSort.length` |


## What it costs

About n log2 n steps: each of the log2 n levels walks every record once to cut and once to merge, 4,880,520 steps for 200,000 records. Inserting one by one costs about n squared over four, ten billion here. The sort relinks records in place; the only extra memory is the recursion's stack of about log2 n halves waiting to be merged.


## Where it came from

Merge sort is credited to John von Neumann, who wrote it in 1945 for the EDVAC. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 3: Sorting and Searching, Addison-Wesley, 1973, section 5.2.4]

Running it on a linked chain, cutting with slow and fast walkers and merging by relinking, is a common exercise with no known first user. [label: folklore]


## Unlocked

- LC 148 Sort List · anchor


## The hook

With the list printed, the coordinator logs each volunteer's hours in a row in the same order, and the hours keep changing as shifts are added. All day the office asks for the total hours of a stretch of the list, say volunteers 40,000 to 90,000, between changes. A running total from the front answers a stretch in two looks but must be redone after every change. Adding up the stretch is always right but slow. Is there a middle way, where a question and a change each cost only a few hundred steps?
