---
stop: sliding-window-median
title: Sliding window median
class: SlidingWindowMedian
builds_on: fixed-size-sliding-window two-heap-median
ideas: I-A0013
borrows: PriorityQueue Arrays
status: draft
date: 2026-12-15
---

## The scene

The telethon's 200,000 gifts are in, in the order they arrived: most between £5 and £100, a few in the thousands, one in a thousand up to £20,000. The treasurer's report shows, at every point in the year, the median of the last 1,001 gifts, so that a handful of huge gifts does not hide what a typical donor gives. That is 199,000 medians, one for each window of 1,001 gifts in a row. Each window shares all but one gift with the window before it.


## In hand

From Fixed-size sliding window: when a window moves on by one, only two numbers change, the one coming in on the right and the one leaving on the left. From Two-heap median: the smaller half of the numbers on a largest-first heap and the larger half on a smallest-first heap, with the median on top of one or both, kept level as each new number arrives.


## First try

Keep the window as a sorted row of 1,001 gifts. At each step, find the leaving gift, close the gap it leaves, slide the new gift into its place, and read the middle of the row. It gives every median right.


## The wall

Every step shifts about a third of the row to close one gap and open another: 100,506,711 shifts for the year, and the cost grows with the width, so a window of 10,001 gifts would cost ten times as much. Two-heap median avoided shifting by using heaps, but a heap can only give up its top; it cannot find the leaving gift somewhere in its middle and take it out.


## The turn

Do not dig the leaving gift out. Write it in a table of pending removals instead, one box per possible amount, and keep two counts of how many gifts in each heap are still in the window. A pending gift stays in its heap, harmless, until it reaches the top; only then is it thrown away, which is the one place a heap can remove from cheaply. Since the median is always read from the tops, the tops are kept clean: after every step, pop any pending gift that has surfaced. The counts, not the heaps' sizes, decide when to move a top across to keep the two halves level.


## The tool

```java
import java.util.PriorityQueue;

public class SlidingWindowMedian {
    public static long moves;                            // numbers shifted in the sorted window, or heap pushes and pops

    // The first try: keep the window as a sorted row. Each step finds the leaving number and closes the gap,
    // then slides the new number into place. Returns twice each window's median.
    public static long[] twiceMediansBySortedWindow(int[] p, int k) {
        int[] row = new int[k];
        for (int i = 0; i < k; i++) StopPriorityQueue.addSorted(row, i, p[i]);
        long[] out = new long[p.length - k + 1];
        out[0] = twiceMiddle(row, k);
        for (int i = k; i < p.length; i++) {
            int at = 0;
            while (row[at] != p[i - k]) at++;            // the leaving number
            for (int j = at; j + 1 < k; j++) { row[j] = row[j + 1]; moves++; }
            StopPriorityQueue.addSorted(row, k - 1, p[i]);
            int j = k - 1; while (j > 0 && row[j - 1] > row[j]) j--;
            moves += k - 1 - j;
            out[i - k + 1] = twiceMiddle(row, k);
        }
        return out;
    }

    public static long twiceMiddle(int[] sorted, int k) {
        return k % 2 == 1 ? 2L * sorted[k / 2] : (long) sorted[k / 2 - 1] + sorted[k / 2];
    }

    // The turn: two heaps as in Two-heap median, the smaller half on a largest-first heap and the larger half
    // on a smallest-first heap. A leaving number is not dug out; it is noted in a table of pending removals,
    // and thrown away only when it reaches the top of its heap. The sizes count only the numbers still in the window.
    public static PriorityQueue<Integer> lower, upper;
    public static int[] pending;
    public static int offset, lowCount, highCount;

    public static void prune(PriorityQueue<Integer> h) {
        while (!h.isEmpty() && pending[h.peek() - offset] > 0) { pending[h.peek() - offset]--; h.poll(); moves++; }
    }

    public static void add(int x) {
        if (lower.isEmpty() || x <= lower.peek()) { lower.add(x); lowCount++; } else { upper.add(x); highCount++; }
        moves++;
    }

    public static void remove(int x) {
        pending[x - offset]++;
        if (x <= lower.peek()) lowCount--; else highCount--;
        prune(lower);
        prune(upper);
    }

    public static void balance() {
        if (lowCount > highCount + 1) { upper.add(lower.poll()); lowCount--; highCount++; moves += 2; prune(lower); }
        else if (highCount > lowCount) { lower.add(upper.poll()); highCount--; lowCount++; moves += 2; prune(upper); }
    }

    public static long[] twiceMedians(int[] p, int k) {
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int v : p) { low = Math.min(low, v); high = Math.max(high, v); }
        offset = low;
        pending = new int[high - low + 1];               // a direct-address table, one box per possible amount
        lower = StopPriorityQueue.largestFirst();
        upper = StopPriorityQueue.smallestFirst();
        lowCount = 0; highCount = 0;
        long[] out = new long[p.length - k + 1];
        for (int i = 0; i < p.length; i++) {
            add(p[i]);
            balance();
            if (i >= k) { remove(p[i - k]); balance(); }
            if (i >= k - 1) out[i - k + 1] = k % 2 == 1 ? 2L * lower.peek() : (long) lower.peek() + upper.peek();
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] gifts = TwoHeapMedian.pledges(200_000, 480_2026L);
        int k = 1_001;
        moves = 0; long[] slow = twiceMediansBySortedWindow(gifts, k); long slowMoves = moves;
        moves = 0; long[] fast = twiceMedians(gifts, k); long fastMoves = moves;
        boolean same = java.util.Arrays.equals(slow, fast);
        long lowest = Long.MAX_VALUE, highest = 0;
        for (long m : fast) { lowest = Math.min(lowest, m); highest = Math.max(highest, m); }
        int[] even = TwoHeapMedian.pledges(30_000, 480_2027L);
        boolean sameEven = java.util.Arrays.equals(twiceMediansBySortedWindow(even, 500), twiceMedians(even, 500));
        boolean sameOne = java.util.Arrays.equals(twiceMediansBySortedWindow(even, 1), twiceMedians(even, 1));
        assert slow.length == 199_000 && same && sameEven && sameOne;
        assert slowMoves == 100_506_711 && fastMoves == 623_771 && lowest == 96 && highest == 116;
        long[] a = twiceMedians(new int[] {1, 3, -1, -3, 5, 3, 6, 7}, 3);
        assert java.util.Arrays.equals(a, new long[] {2, -2, -2, 6, 10, 12});
        assert java.util.Arrays.equals(twiceMedians(new int[] {1, 2, 3, 4, 2, 3, 1, 4, 2}, 3), new long[] {4, 6, 6, 6, 4, 6, 4});
        assert twiceMedians(new int[] {2147483647, 2147483647}, 2)[0] == 4_294_967_294L;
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
| The year's gifts | two-heap-median | `TwoHeapMedian.pledges` |
| The first try: a sorted window, shifted at every step | new | `SlidingWindowMedian.twiceMediansBySortedWindow`, `SlidingWindowMedian.twiceMiddle` |
| Slide a gift into a sorted row | priority-queue | `StopPriorityQueue.addSorted` |
| The two heaps | priority-queue | `StopPriorityQueue.largestFirst`, `StopPriorityQueue.smallestFirst` |
| Take a gift in, note a gift as leaving | new | `SlidingWindowMedian.add`, `SlidingWindowMedian.remove` |
| Throw away pending gifts that reach a top | new | `SlidingWindowMedian.prune` |
| Keep the halves level by their live counts | new | `SlidingWindowMedian.balance` |
| Every window's median | new | `SlidingWindowMedian.twiceMedians` |


## What it costs

The heaps take 623,771 pushes and pops for the year, each about ten comparisons on a heap of a thousand, against 100,506,711 shifts for the sorted window; the medians agree, from £48 to £58. Pending gifts can make a heap hold more than half the window for a while, and the table of pending removals needs one box per possible amount.


## Where it came from

Leaving a deleted item in a heap and discarding it when it reaches the top, so-called lazy deletion, is a long-standing programming technique with no single source that I know of. [label: unknown]

Combining it with the two heaps of a running median to get the median of every window is a standard exercise in interview collections. [label: folklore]


## Unlocked

- LC 480 Sliding Window Median · anchor
- LC 3505 Minimum Operations to Make Elements Within K Subarrays Equal · combo


## The hook

The charity shop's volunteers each give the times they can cover, and many of the times overlap. The manager wants the stretches of the week when at least one volunteer is in, joined into as few separate blocks as possible. Comparing every pair of times is slow and easy to get wrong. If the times are sorted by when they start, can one walk along them join every overlap?
