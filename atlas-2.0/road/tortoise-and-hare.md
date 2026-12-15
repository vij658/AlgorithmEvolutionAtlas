---
stop: tortoise-and-hare
title: Tortoise and hare
class: TortoiseAndHare
builds_on: linked-list
ideas: I-L0051
borrows:
status: draft
date: 2026-12-15
---

## The scene

The report program is still running from last night. The merged chain from the two tills should hold 20,000 orders, and printing it should take a moment. Somewhere in the merge a link went wrong: the record for order 20,000, which ought to point to nothing, points back to order 7,001. Following the chain now prints orders 7,001 to 20,000 again, and again, forever. The manager does not need the bad link found yet. She needs the report program to notice, before it prints, that the chain it was handed goes round in a circle, and the old till has room for only a couple of extra numbers.

## In hand

From Linked node you have records that hold a name and a link to the next one, with `LinkedNode.chainOf` to build a chain and `LinkedNode.nodeAt` to walk to a position. From Linked list you have the hash table: `StopLinkedList.addWord` keeps a set of names and says whether a name was already in it, and `StopLinkedList.hashOf` turns any number into a real box number, even a negative one. From Fast and slow pointers you have the habit of two fingers moving along one row at different paces, and Merge two sorted lists made the chain that is now broken. This chapter uses the set to make a first try, the box number for a row of jumps, and the two paces for the cure.

## First try

Remember where you have been. Walk the chain and put each name into the set from Linked list. A healthy chain runs out with every name new. A broken chain sooner or later hands you a name the set already holds, and that is the proof of a loop. On the till's chain the walk meets order 7,001 for the second time on its 20,001st record, and it is right.

## The wall

To be right it had to hold every name it met: 20,000 names in the set, in 40,001 boxes, before the repeat showed up. That is a second copy of the whole day's chain, on the till that could not spare room for one copy in Merge two sorted lists. Counting does not save you either: you could stop after 20,000 steps if you trusted the count, but the count is exactly what a broken chain cannot tell you, and a chain with a loop near its end looks the same as a long healthy one for a long time.

## The turn

Send two walkers in at the front. The tortoise takes one link each round; the hare takes two. If the chain has an end, the hare gets there first and you know there is no loop. If it has a loop, both walkers end up going round it, and there the hare is chasing the tortoise from behind. Each round the hare moves one link more than the tortoise, so the gap between them shrinks by exactly one. A gap that shrinks by one each round cannot jump over zero: on some round the hare lands on the very record the tortoise is standing on. It is the pigeonhole idea in motion: the hare has no way of slipping past without sharing a place.

On the till's chain the tortoise reaches order 7,001 after 7,000 rounds, and by then the hare is 7,000 links further round the 13,000-record loop, which leaves it 6,000 links behind. Six thousand more rounds close that gap, and they meet after 13,000 rounds holding two places instead of 20,000 names. The new thing is not the two paces, which you had on a row; it is that on a chain with no end, the difference in pace becomes a promise that they meet.

The same chase works wherever each place tells you the next place. In a row of jumps, box i sends you nums[i] boxes on, wrapping round the row like a clock face, which is the box number from Linked list. A tortoise and a hare started from a box find whether its path ends in a circle; the only extra care is that every jump in the circle must go the same way, and a box that jumps to itself does not count.

## The tool

```java
public class TortoiseAndHare {
    public static long rounds;                           // rounds walked, one per step of the slower walker

    // The till's chain: n orders, "order 1" to "order n", and if loopTo > 0 the last record's link
    // goes back to order loopTo instead of to nothing.
    public static LinkedNode.Node faultyChain(int n, int loopTo) {
        String[] names = new String[n];
        for (int i = 0; i < n; i++) names[i] = "order " + (i + 1);
        LinkedNode.Node head = LinkedNode.chainOf(names);
        if (loopTo > 0) LinkedNode.nodeAt(head, n - 1).next = LinkedNode.nodeAt(head, loopTo - 1);
        return head;
    }

    // The first try: remember every name met in a table, and call it a loop when a name comes round again.
    // Returns how many records the table had to hold when it knew the answer.
    public static int namesRememberedByMarking(LinkedNode.Node head, int boxes) {
        LinkedNode.Node[] seen = new LinkedNode.Node[boxes];
        int held = 0;
        for (LinkedNode.Node at = head; at != null; at = at.next) {
            rounds++;
            if (!StopLinkedList.addWord(seen, at.name)) return held;
            held++;
        }
        return held;
    }

    // Two walkers from the front, the hare two links a round, the tortoise one.
    // If the hare reaches the end there is no loop; if it lands on the tortoise there is one.
    public static boolean hasLoop(LinkedNode.Node head) {
        LinkedNode.Node tortoise = head, hare = head;
        while (hare != null && hare.next != null) {
            rounds++;
            tortoise = tortoise.next;
            hare = hare.next.next;
            if (tortoise == hare) return true;
        }
        return false;
    }

    // The same walk on a row of jumps: box i sends you nums[i] boxes on, round the row as on a clock face.
    // The remainder that always lands in a real box comes from Linked list.
    public static int jump(int[] nums, int i) {
        return StopLinkedList.hashOf((long) i + nums[i], nums.length);
    }

    // A loop of the row: every jump in it goes the same way and it has more than one box.
    // Each start is walked by a tortoise and a hare; boxes that led nowhere are set to 0 so no start is walked twice.
    public static boolean circularLoop(int[] nums) {
        int n = nums.length;
        for (int start = 0; start < n; start++) {
            if (nums[start] == 0) continue;
            boolean forward = nums[start] > 0;
            int tortoise = start, hare = start;
            while (true) {
                rounds++;
                int t = jump(nums, tortoise);
                int h1 = jump(nums, hare);
                if (nums[t] == 0 || (nums[t] > 0) != forward) break;
                if (nums[h1] == 0 || (nums[h1] > 0) != forward) break;
                int h2 = jump(nums, h1);
                if (nums[h2] == 0 || (nums[h2] > 0) != forward) break;
                tortoise = t;
                hare = h2;
                if (tortoise == hare) {
                    if (jump(nums, tortoise) == tortoise) break;      // a box that jumps to itself is no loop
                    return true;
                }
            }
            int at = start;                                           // this path leads nowhere: clear it
            while (nums[at] != 0 && (nums[at] > 0) == forward) {
                int next = jump(nums, at);
                nums[at] = 0;
                at = next;
            }
        }
        return false;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        rounds = 0;
        assert namesRememberedByMarking(faultyChain(20_000, 7_001), 40_001) == 20_000 && rounds == 20_001;
        rounds = 0;
        assert hasLoop(faultyChain(20_000, 7_001)) && rounds == 13_000;
        rounds = 0;
        assert !hasLoop(faultyChain(20_000, 0)) && rounds == 10_000;
        assert hasLoop(faultyChain(5, 3)) && !hasLoop(faultyChain(1, 0)) && hasLoop(faultyChain(1, 1));
        assert jump(new int[]{2, -1, 1, 2, 2}, 1) == 0 && jump(new int[]{2, -1, 1, 2, 2}, 4) == 1;
        assert circularLoop(new int[]{2, -1, 1, 2, 2});
        assert !circularLoop(new int[]{-1, -2, -3, -4, -5, 6});
        assert circularLoop(new int[]{1, -1, 5, 1, 4}) && !circularLoop(new int[]{-1, 2});
    }

    public static void main(String[] args) {
        selfCheck();
        rounds = 0;
        int held = namesRememberedByMarking(faultyChain(20_000, 7_001), 40_001);
        System.out.println("marking: " + held + " names held, " + rounds + " records visited");
        rounds = 0;
        boolean loop = hasLoop(faultyChain(20_000, 7_001));
        System.out.println("two walkers: loop " + loop + " after " + rounds + " rounds, two places held");
        for (int loopTo : new int[]{1, 10_000, 19_999, 20_000}) {
            rounds = 0;
            hasLoop(faultyChain(20_000, loopTo));
            System.out.println("last record linked back to order " + loopTo + ": they meet after " + rounds + " rounds");
        }
    }
}
```

## In pieces

| Piece | From | Method |
|---|---|---|
| Build the till's chain of orders | linked-node | `LinkedNode.chainOf` |
| Walk to the record whose link went wrong | linked-node | `LinkedNode.nodeAt` |
| The faulty chain itself | new | `TortoiseAndHare.faultyChain` |
| Remember every name met | linked-list | `StopLinkedList.addWord` |
| The first try: mark and wait for a repeat | new | `TortoiseAndHare.namesRememberedByMarking` |
| Two walkers at one and two links a round | new | `TortoiseAndHare.hasLoop` |
| A jump that always lands in a real box | linked-list | `StopLinkedList.hashOf` |
| One jump in the row | new | `TortoiseAndHare.jump` |
| A same-way loop in a row of jumps | new | `TortoiseAndHare.circularLoop` |

## What it costs

On the till's chain the two walkers met after 13,000 rounds, with three links followed per round, and held two places: no table, no copy. The rounds are never more than the number of records: of the faulty links I tried, sending the last record back to order 1 took the most, 20,000 rounds, and a healthy chain is settled in 10,000 rounds, when the hare runs off the end. The marking walk took 20,001 steps and held 20,000 names. On a row of jumps, each path that leads nowhere is set to 0 as it is given up, so a box is cleared at most once and is never walked from again.

## Where it came from

Donald Knuth credits the method of two pointers at different speeds to Robert W. Floyd, in The Art of Computer Programming, though Floyd himself does not appear to have published it; it is known as Floyd's cycle-finding algorithm [label: documented] [src: Wikipedia, Cycle detection].

The name comes from the old fable of the tortoise and the hare, a race between a slow runner and a fast one; who first used it for this method is not known [label: unknown].

## Unlocked

- LC 141 Linked List Cycle · anchor
- LC 457 Circular Array Loop · structure

## The hook

The report prints at last, and the accountant opens its last column: a formula for each order, like ((price × 2) + tip) × tax, copied by hand from the till's screen. The spreadsheet refuses 3 of the 20,000 rows and will not say which, only that a bracket somewhere does not close or closes the wrong kind. Counting opening and closing brackets is not enough, because ( [ ) ] has two of each and is still wrong. Can the stack from Stack, which already remembers the most recent thing first, tell you which rows are well made, in one pass each?
