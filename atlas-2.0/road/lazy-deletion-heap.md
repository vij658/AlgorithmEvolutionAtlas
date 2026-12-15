---
stop: lazy-deletion-heap
title: Lazy deletion heap
class: LazyDeletionHeap
builds_on: priority-queue linked-list
ideas: I-A0872
borrows: PriorityQueue
status: draft
date: 2026-12-15
---

## The scene

A year after the thank-you party, the host runs it again, with the same 100,000 pledges arriving and the largest open pledge read out after every fourth. But this year donors can use the new app during the evening: 12,675 times someone changes the amount of a pledge they made earlier, and 8,448 times someone withdraws one. A withdrawn pledge must never be read out, and a changed pledge must be read out at its new amount, whenever its turn comes. The host still needs the next name the moment the music stops.


## In hand

From Priority queue we have `StopPriorityQueue.largestFirst`, a bag that always gives up its largest item first and counts its own comparisons, and each pledge goes in as one number, its amount followed by its pledge number. From Linked list we have the table with a short list in each box: `StopLinkedList.put` and `StopLinkedList.get` record and look up a value for any pledge number in a step or two.


## First try

Keep each open pledge's current amount in the table. When a donor changes or withdraws a pledge, take pledges off the top of the bag until that one comes out, put the others back, and add the new amount if it was a change.


## The wall

The bag only promises its top. A small pledge sits near the bottom, so reaching it means taking out almost everything above it and putting it all back. The evening took 7,367,612,650 comparisons, nearly all of them spent digging for £20 pledges and then refilling the bag.


## The turn

Stop digging. The bag does not need to be right everywhere, only at the top, at the moment the host reads from it. So let the table be the truth and the bag hold suggestions. A change adds a fresh entry with the new amount and updates the table; the old entry stays in the bag, now out of date. A withdrawal only marks the pledge as gone in the table. When the host needs a name, look at the top: if the table still holds that amount for that pledge, read it out and mark it gone; if not, it is stale, so throw it away and look again.

The evening reads out the same 25,000 pledges, £8,720,461 in all, the first at £62 after four pledges and the last at £80. The same 6,552 changes and withdrawals arrive too late, for pledges already read out or withdrawn, and £2,915,039 is still pledged at the end. The lazy way took 1,231,287 comparisons. Only 26 stale entries ever reached the top and were thrown away; the rest are still sitting quietly in the bag, which grew to 83,695 entries instead of staying at the number of open pledges.


## The tool

```java
import java.util.PriorityQueue;

public class LazyDeletionHeap {
    public static final int NEW = 0, CHANGE = 1, WITHDRAW = 2, READ = 3;
    public static final int IDS = 100_000;               // pledge numbers run from 0 to 99,999

    // A pledge goes into the bag as one number: its amount, then its pledge number, so the largest amount comes out first.
    public static int key(int amount, int id) {
        return amount * IDS + id;
    }

    public static int amountOf(int key) { return key / IDS; }
    public static int idOf(int key) { return key % IDS; }

    // The night: {kind, pledge, amount} for each event. A read-out after every fourth new pledge;
    // now and then a donor changes an earlier pledge or withdraws it.
    public static int[][] night(int pledges, long seed) {
        int[][] e = new int[pledges * 2][];
        int n = 0;
        long x = seed;
        for (int i = 0; i < pledges; i++) {
            x = next(x);
            e[n++] = new int[] {NEW, i, amount(x)};
            x = next(x);
            int r = (int) ((x >>> 33) % 24);
            int earlier = (int) ((x >>> 7) % (i + 1));
            if (r < 3) { x = next(x); e[n++] = new int[] {CHANGE, earlier, amount(x)}; }
            else if (r < 5) e[n++] = new int[] {WITHDRAW, earlier, 0};
            if (i % 4 == 3) e[n++] = new int[] {READ, 0, 0};
        }
        int[][] out = new int[n][];
        for (int i = 0; i < n; i++) out[i] = e[i];
        return out;
    }

    public static long next(long x) {
        return x * 6364136223846793005L + 1442695040888963407L;
    }

    public static int amount(long x) {
        int r = (int) ((x >>> 33) % 1_000);
        if (r == 0) return 5_000 + (int) ((x >>> 13) % 15_001);   // one in a thousand: £5,000 to £20,000
        if (r < 20) return 100 + (int) ((x >>> 13) % 4_901);      // one in fifty: £100 to £5,000
        return 5 + (int) ((x >>> 13) % 96);                       // the rest: £5 to £100
    }

    // The first try: to change or withdraw a pledge, take pledges off the top until it comes out,
    // then put the others back. The table says each open pledge's current amount.
    // Returns {pledges read out, pounds read out, events too late to matter, the first read, the last read, pounds still open}.
    public static long[] byDigging(int[][] night) {
        PriorityQueue<Integer> bag = StopPriorityQueue.largestFirst();
        StopLinkedList.Entry[] current = StopLinkedList.newTable(2 * IDS + 1);
        long reads = 0, pounds = 0, late = 0, first = -1, last = -1;
        int[] held = new int[IDS];
        for (int[] ev : night) {
            int id = ev[1];
            if (ev[0] == NEW) { StopLinkedList.put(current, id, ev[2]); bag.add(key(ev[2], id)); continue; }
            if (ev[0] == READ) {
                if (bag.isEmpty()) continue;
                int top = bag.poll();
                StopLinkedList.put(current, idOf(top), -1);
                reads++; pounds += amountOf(top); last = amountOf(top);
                if (first < 0) first = last;
                continue;
            }
            int had = StopLinkedList.get(current, id, -1);
            if (had < 0) { late++; continue; }            // already read out or withdrawn
            int k = 0, want = key(had, id);
            while (true) {                                 // dig down to it
                int top = bag.poll();
                if (top == want) break;
                held[k++] = top;
            }
            for (int i = 0; i < k; i++) bag.add(held[i]);
            if (ev[0] == CHANGE) { StopLinkedList.put(current, id, ev[2]); bag.add(key(ev[2], id)); }
            else StopLinkedList.put(current, id, -1);
        }
        return new long[] {reads, pounds, late, first, last, openPounds(current)};
    }

    // The turn: never dig. A change adds a fresh entry and updates the table; a withdrawal only updates the table.
    // When an entry reaches the top, keep it only if the table still agrees with it.
    // Returns the same six numbers, then {stale entries thrown away, the largest the bag grew}.
    public static long[] lazily(int[][] night) {
        PriorityQueue<Integer> bag = StopPriorityQueue.largestFirst();
        StopLinkedList.Entry[] current = StopLinkedList.newTable(2 * IDS + 1);
        long reads = 0, pounds = 0, late = 0, first = -1, last = -1, stale = 0, biggest = 0;
        for (int[] ev : night) {
            int id = ev[1];
            if (ev[0] == NEW || ev[0] == CHANGE) {
                if (ev[0] == CHANGE && StopLinkedList.get(current, id, -1) < 0) { late++; continue; }
                StopLinkedList.put(current, id, ev[2]);
                bag.add(key(ev[2], id));
                biggest = Math.max(biggest, bag.size());
                continue;
            }
            if (ev[0] == WITHDRAW) {
                if (StopLinkedList.get(current, id, -1) < 0) late++;
                else StopLinkedList.put(current, id, -1);
                continue;
            }
            int top = topThatStillHolds(bag, current);
            if (top < 0) continue;
            stale += discarded;
            bag.poll();
            StopLinkedList.put(current, idOf(top), -1);
            reads++; pounds += amountOf(top); last = amountOf(top);
            if (first < 0) first = last;
        }
        return new long[] {reads, pounds, late, first, last, openPounds(current), stale, biggest};
    }

    public static long discarded;                         // stale entries thrown away by the last look at the top

    // Throw away top entries the table no longer agrees with; return the first one it does agree with, or -1.
    public static int topThatStillHolds(PriorityQueue<Integer> bag, StopLinkedList.Entry[] current) {
        discarded = 0;
        while (!bag.isEmpty()) {
            int top = bag.peek();
            if (StopLinkedList.get(current, idOf(top), -1) == amountOf(top)) return top;
            bag.poll();
            discarded++;
        }
        return -1;
    }

    // What is still pledged at the end: every pledge the table still holds an amount for.
    public static long openPounds(StopLinkedList.Entry[] current) {
        long sum = 0;
        for (int id = 0; id < IDS; id++) sum += Math.max(0, StopLinkedList.get(current, id, -1));
        return sum;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[][] night = night(IDS, 3408_2026L);
        int changes = 0, withdrawals = 0;
        for (int[] ev : night) { if (ev[0] == CHANGE) changes++; if (ev[0] == WITHDRAW) withdrawals++; }

        StopPriorityQueue.compares = 0;
        long[] dug = byDigging(night);
        long digging = StopPriorityQueue.compares;

        StopPriorityQueue.compares = 0;
        long[] lazy = lazily(night);
        long lazyCompares = StopPriorityQueue.compares;

        assert night.length == 146_123 && changes == 12_675 && withdrawals == 8_448;
        assert dug[0] == 25_000 && dug[1] == 8_720_461 && dug[2] == 6_552 && dug[3] == 62 && dug[4] == 80 && dug[5] == 2_915_039;
        assert digging == 7_367_612_650L;
        for (int i = 0; i < 6; i++) assert lazy[i] == dug[i];                // the same night, read out the same way
        assert lazy[6] == 26 && lazy[7] == 83_695 && lazyCompares == 1_231_287;
    }

    public static void main(String[] args) {
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A pledge as one number, and back | new | `LazyDeletionHeap.key`, `LazyDeletionHeap.amountOf`, `LazyDeletionHeap.idOf` |
| The night's events | new | `LazyDeletionHeap.night`, `LazyDeletionHeap.next`, `LazyDeletionHeap.amount` |
| A bag that gives up its largest first | priority-queue | `StopPriorityQueue.largestFirst` |
| The table of current amounts | linked-list | `StopLinkedList.newTable`, `StopLinkedList.put`, `StopLinkedList.get` |
| The first try: dig down to a pledge | new | `LazyDeletionHeap.byDigging` |
| Throw away stale entries at the top | new | `LazyDeletionHeap.topThatStillHolds` |
| Change and withdraw by updating the table | new | `LazyDeletionHeap.lazily` |
| What is still pledged at the end | new | `LazyDeletionHeap.openPounds` |


## What it costs

Every change adds one entry and every entry is thrown away at most once, so the whole evening costs the number of entries ever added times the logarithm of the bag's size, plus one table look per entry seen at the top. The price is room: stale entries stay in the bag until they reach the top, so it can hold every entry ever added.


## Where it came from

Leaving outdated entries in a priority queue and skipping them when they surface is how Dijkstra's shortest paths are commonly coded when the queue cannot lower a key. [label: documented] [src: R. Sedgewick and K. Wayne, Algorithms, 4th edition, Addison-Wesley, 2011, section 4.4, lazy implementation of Dijkstra's algorithm]

The same habit for plain priority queues with changes and removals, called lazy deletion, is programming folklore. [label: folklore]


## Unlocked

- LC 3408 Design Task Manager · anchor
- LC 3080 Mark Elements on Array by Performing Queries · structure
- LC 3092 Most Frequent IDs · structure


## The hook

At the end of the evening the children's table gets a puzzle: the night's total, 8,720,461, printed on a card, and they may cross out three digits to leave the smallest number they can. Trying every way to choose three of seven digits works for a card, but not for a 100,000-digit number. Is there a rule that decides each digit as you read it, left to right?
