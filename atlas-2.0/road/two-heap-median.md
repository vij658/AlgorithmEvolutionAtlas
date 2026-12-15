---
stop: two-heap-median
title: Two-heap median
class: TwoHeapMedian
builds_on: priority-queue
ideas: I-A0873
borrows: PriorityQueue
status: draft
date: 2026-12-15
---

## The scene

On the last night of telethon week, 100,000 pledges come in by phone and online, most between £5 and £100, a few in the thousands. The presenter has been told never to quote the average, because one £20,000 pledge drags it up and makes a £20 donor feel small. She quotes the middle pledge instead, the median, and she wants it on her screen after every single pledge, the moment it lands, all night, without a pause while someone does the arithmetic.


## In hand

From Priority queue we have two bags, `StopPriorityQueue.largestFirst` and `StopPriorityQueue.smallestFirst`, each promising only its top, and both counting their comparisons. We also have `StopPriorityQueue.addSorted`, which walks a new pledge in from the end of a sorted row to its place, and we can compare two pledges.


## First try

Keep every pledge in a sorted row, walking each new one in from the end to its place. Then the median is the middle of the row, or the average of the two middle pledges when the count is even.


## The wall

Each new pledge walks past every larger pledge already in the row, and about half of them are larger, so the night costs 2,471,734,851 comparisons. The presenter needs one number, the middle, and the sorted row is keeping every pledge in its exact place for nothing.


## The turn

Split the pledges into two halves at the middle. The smaller half goes in a largest-first bag, so its top is the biggest of the small pledges. The larger half goes in a smallest-first bag, so its top is the smallest of the large pledges. Those two tops stand on either side of the middle. Let the smaller half hold one extra pledge when the count is odd, and then the median is its top; when the count is even, it is halfway between the two tops.

A new pledge goes into the smaller half if it is no bigger than that half's top, and into the larger half otherwise. If the halves are now two apart, move one top across to the other bag. Each pledge costs a few comparisons in each bag: 1,766,082 for the whole night, and the medians agree with the sorted row every time. The first pledge is £86; after ten pledges the median is £50, and after the night it is £54. It changed 1,270 times, and after the first thousand pledges it never left the range from £52 to £55.


## The tool

```java
import java.util.PriorityQueue;

public class TwoHeapMedian {

    // The telethon's pledges, in pounds, from a fixed rule: most £5 to £100, one in fifty up to £5,000,
    // one in a thousand up to £20,000.
    public static int[] pledges(int n, long seed) {
        int[] p = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int r = (int) ((x >>> 33) % 1_000);
            if (r == 0) p[i] = 5_000 + (int) ((x >>> 13) % 15_001);
            else if (r < 20) p[i] = 100 + (int) ((x >>> 13) % 4_901);
            else p[i] = 5 + (int) ((x >>> 13) % 96);
        }
        return p;
    }

    // The first try: keep every pledge in a sorted row and read the middle after each one.
    // Returns twice the median after every pledge, so a half pound stays a whole number.
    public static long[] twiceMediansBySortedRow(int[] p) {
        int[] row = new int[p.length];
        long[] out = new long[p.length];
        for (int n = 0; n < p.length; n++) {
            StopPriorityQueue.addSorted(row, n, p[n]);
            int size = n + 1;
            out[n] = size % 2 == 1 ? 2L * row[size / 2] : (long) row[size / 2 - 1] + row[size / 2];
        }
        return out;
    }

    // The turn: the smaller half in a largest-first bag, the larger half in a smallest-first bag.
    // The smaller half may hold one more. The middle is on top of one bag or the two.
    public static PriorityQueue<Integer> lower, upper;

    public static void start() {
        lower = StopPriorityQueue.largestFirst();
        upper = StopPriorityQueue.smallestFirst();
    }

    public static void add(int pledge) {
        if (lower.isEmpty() || pledge <= lower.peek()) lower.add(pledge); else upper.add(pledge);
        if (lower.size() > upper.size() + 1) upper.add(lower.poll());     // move the top across to keep the halves level
        else if (upper.size() > lower.size()) lower.add(upper.poll());
    }

    public static long twiceMedian() {
        return lower.size() > upper.size() ? 2L * lower.peek() : (long) lower.peek() + upper.peek();
    }

    public static long[] twiceMedians(int[] p) {
        start();
        long[] out = new long[p.length];
        for (int n = 0; n < p.length; n++) { add(p[n]); out[n] = twiceMedian(); }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] p = pledges(100_000, 295_2026L);

        StopPriorityQueue.compares = 0;
        long[] slow = twiceMediansBySortedRow(p);
        long sortedCompares = StopPriorityQueue.compares;

        StopPriorityQueue.compares = 0;
        long[] fast = twiceMedians(p);
        long heapCompares = StopPriorityQueue.compares;

        boolean same = true;
        int changes = 0, lowest = Integer.MAX_VALUE, highest = 0;
        for (int i = 0; i < p.length; i++) {
            same &= slow[i] == fast[i];
            if (i > 0 && fast[i] != fast[i - 1]) changes++;
            if (i >= 999) { lowest = (int) Math.min(lowest, fast[i]); highest = (int) Math.max(highest, fast[i]); }
        }

        start(); add(1); add(2); long a = twiceMedian(); add(3); long b = twiceMedian();

        assert p[0] == 86 && fast[0] == 172 && fast[1] == 183 && fast[9] == 100 && fast[99] == 113 && fast[99_999] == 108;
        assert same && sortedCompares == 2_471_734_851L && heapCompares == 1_766_082;
        assert changes == 1_270 && lowest == 104 && highest == 110;         // after 1,000 pledges: between £52 and £55
        assert a == 3 && b == 4 && lower.size() == 2 && upper.size() == 1;  // 1, 2: £1.50; 1, 2, 3: £2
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
| The night's pledges | new | `TwoHeapMedian.pledges` |
| Walk each pledge into a sorted row | priority-queue | `StopPriorityQueue.addSorted` |
| The first try: read the middle of the row | new | `TwoHeapMedian.twiceMediansBySortedRow` |
| The smaller half, largest on top | priority-queue | `StopPriorityQueue.largestFirst` |
| The larger half, smallest on top | priority-queue | `StopPriorityQueue.smallestFirst` |
| Two empty halves | new | `TwoHeapMedian.start` |
| Add a pledge and level the halves | new | `TwoHeapMedian.add` |
| The middle from the two tops | new | `TwoHeapMedian.twiceMedian` |
| The median after every pledge | new | `TwoHeapMedian.twiceMedians` |


## What it costs

Each new pledge costs a few bag operations, each about the logarithm of the number of pledges, and reading the median costs nothing: it sits on top. The two bags together hold every pledge, the same room as the sorted row. Removing a pledge that was cancelled would need the lazy deletion from earlier.


## Where it came from

Keeping a running median with a max-heap for the lower half and a min-heap for the upper half is programming folklore, standard in courses and interview collections. [label: folklore]


## Unlocked

- LC 295 Find Median from Data Stream · anchor


## The hook

Next year's fun run crosses the park on a path of numbered paving stones, each sponsored with a pledge or marked with a forfeit to pay. A runner may jump at most a few stones ahead at a time and must land on the last stone. Which landings collect the most? Trying every route is hopeless, but the best total for each stone depends only on the best totals of the few stones before it.
