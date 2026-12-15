---
stop: sliding-window-maximum-monotonic-deq
title: Sliding window maximum (monotonic deque)
class: SlidingWindowMaximumMonotonicDeq
builds_on: fixed-size-sliding-window next-greater-element deque
ideas: I-A0012
borrows:
status: draft
date: 2026-12-15
---

## The scene

The website wants one more line under the telethon's year of figures: the pledges taken in each of the 525,600 minutes of the year, each between £0 and £999. For every hour-long window, sixty minutes in a row, the line shows the best minute inside it, so a visitor can point at any moment and see the high mark of the hour around it. That is 525,541 windows. The web team then asks for the same line with day-long windows, 1,440 minutes each, and for the longest calm stretch, where the best and worst minutes are within £100 of each other.


## In hand

From Fixed-size sliding window we have the window that moves one minute at a time, keeping a running total by adding the minute that comes in and taking off the one that drops out, and `FixedSizeSlidingWindow.takings`, a row of minute takings. From Next greater element we have a stack of waiting posts, where a taller new post pops every shorter one. From Deque we have `StopDeque`, a row that can be pushed and popped at both ends.


## First try

For each window, look at its sixty minutes and keep the largest. The sliding total does not carry over: a total can take off the minute that leaves, but a best cannot. When the best minute slides out, nothing in a single number says which minute is now best.


## The wall

Looking at every window costs 59 comparisons per window: 31,006,919 for the hour line. The day line costs 1,439 per window, 754,267,679 in all. The longer the window, the worse it gets, though neighbouring windows share all but one minute.


## The turn

Ask which minutes in the window could ever be the best of some later window. A minute that has a larger or equal minute after it, inside the window, never can: the later one stays in the window at least as long and beats it. So keep only the minutes that have no larger minute after them. Their values fall from the oldest to the newest, like the waiting posts on the stack in Next greater element.

Keep their places in a deque. A new minute pops from the back every place whose minute it beats or matches, then goes on the back. The front is the oldest survivor and the largest; when it slides out of the window, pop it from the front. The best of every window is the minute at the front.

Each minute is pushed once and popped at most once, so the hour line costs 1,568,379 steps and the day line 1,576,631, almost the same, against 31,006,919 and 754,267,679 for looking. The quietest hour of the year still had a best minute of £834. Two such deques, one for the highest and one for the lowest, give the longest calm stretch: only 7 minutes, in a year of takings this jumpy.


## The tool

```java
public class SlidingWindowMaximumMonotonicDeq {
    public static long looks;                            // minutes compared

    // The first try: for every window, look at all of its minutes.
    public static int[] maxByLooking(int[] row, int k) {
        int[] out = new int[row.length - k + 1];
        for (int s = 0; s < out.length; s++) {
            int best = row[s];
            for (int i = s + 1; i < s + k; i++) { looks++; if (row[i] > best) best = row[i]; }
            out[s] = best;
        }
        return out;
    }

    // The turn: a deque of places whose minutes fall from front to back. A new minute pops from the back every
    // place it beats, as the posts were popped in Next greater element; the front leaves when it slides out.
    // The front is always the best minute of the window.
    public static int[] max(int[] row, int k) {
        int[] out = new int[row.length - k + 1];
        int[] d = StopDeque.newDeque(k + 1);
        for (int i = 0; i < row.length; i++) {
            while (StopDeque.size(d) > 0 && row[StopDeque.peekBack(d)] <= row[i]) { looks++; StopDeque.popBack(d); }
            StopDeque.pushBack(d, i);
            if (StopDeque.peekFront(d) <= i - k) StopDeque.popFront(d);
            if (i >= k - 1) out[i - k + 1] = row[StopDeque.peekFront(d)];
        }
        return out;
    }

    // Longest stretch whose highest and lowest minutes differ by at most `limit`: two deques, one for the highest
    // and one for the lowest, and a left end that moves on while the stretch is too wide.
    public static int longestCalmStretch(int[] row, int limit) {
        int[] hi = StopDeque.newDeque(row.length + 1), lo = StopDeque.newDeque(row.length + 1);
        int left = 0, best = 0;
        for (int i = 0; i < row.length; i++) {
            while (StopDeque.size(hi) > 0 && row[StopDeque.peekBack(hi)] <= row[i]) StopDeque.popBack(hi);
            while (StopDeque.size(lo) > 0 && row[StopDeque.peekBack(lo)] >= row[i]) StopDeque.popBack(lo);
            StopDeque.pushBack(hi, i);
            StopDeque.pushBack(lo, i);
            while (row[StopDeque.peekFront(hi)] - row[StopDeque.peekFront(lo)] > limit) {
                left++;
                if (StopDeque.peekFront(hi) < left) StopDeque.popFront(hi);
                if (StopDeque.peekFront(lo) < left) StopDeque.popFront(lo);
            }
            best = Math.max(best, i - left + 1);
        }
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        int[] t = max(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3);
        assert t.length == 6 && t[0] == 3 && t[1] == 3 && t[2] == 5 && t[3] == 5 && t[4] == 6 && t[5] == 7;
        assert longestCalmStretch(new int[]{8, 2, 4, 7}, 4) == 2 && longestCalmStretch(new int[]{10, 1, 2, 4, 7, 2}, 5) == 4;
        assert longestCalmStretch(new int[]{4, 2, 2, 2, 4, 4, 2, 2}, 0) == 3;
        int[] year = FixedSizeSlidingWindow.takings(525_600);
        looks = 0;
        int[] slow = maxByLooking(year, 60);
        long a = looks;
        looks = 0; StopDeque.moves = 0;
        int[] fast = max(year, 60);
        long b = looks + StopDeque.moves;
        for (int i = 0; i < fast.length; i++) assert slow[i] == fast[i];
        looks = 0;
        int[] slowDay = maxByLooking(year, 1_440);
        long c = looks;
        looks = 0; StopDeque.moves = 0;
        int[] fastDay = max(year, 1_440);
        long e = looks + StopDeque.moves;
        for (int i = 0; i < fastDay.length; i++) assert slowDay[i] == fastDay[i];
        int lowest = 1_000;
        for (int x : fast) lowest = Math.min(lowest, x);
        assert fast.length == 525_541 && a == 31_006_919L && b == 1_568_379L;
        assert c == 754_267_679L && e == 1_576_631L && lowest == 834 && longestCalmStretch(year, 100) == 7;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| A year of minute takings | fixed-size-sliding-window | `FixedSizeSlidingWindow.takings` |
| The first try: look at every window | new | `SlidingWindowMaximumMonotonicDeq.maxByLooking` |
| A row open at both ends | deque | `StopDeque.newDeque` |
| Pop the minutes the new one beats | deque | `StopDeque.popBack` |
| Add the new minute's place | deque | `StopDeque.pushBack` |
| Drop the place that slid out | deque | `StopDeque.popFront` |
| The best of the window | deque | `StopDeque.peekFront` |
| The best of every window | new | `SlidingWindowMaximumMonotonicDeq.max` |
| Longest stretch with best and worst close | new | `SlidingWindowMaximumMonotonicDeq.longestCalmStretch` |


## What it costs

Every place enters the deque once and leaves it at most once, so the whole year costs about three steps per minute whatever the window's width: 1,568,379 for an hour and 1,576,631 for a day. Looking costs the window's width per window. The deque holds at most one window of places.


## Where it came from

Keeping a falling queue of candidates to find the maximum of every window in one pass is a standard technique in programming contests and textbooks on data structures; I do not know who first wrote it down. [label: unknown]

The deque itself, a list that grows and shrinks at both ends, was named by Knuth, who credits the term to E. J. Schweppe. [label: documented] [src: D. E. Knuth, The Art of Computer Programming, Vol. 1: Fundamental Algorithms, Addison-Wesley, 1968, section 2.2.1]


## Unlocked

- LC 239 Sliding Window Maximum · anchor
- LC 1499 Max Value of Equation · structure
- LC 2762 Continuous Subarrays · combo
- LC 2969 Minimum Number of Coins for Fruits II · combo
- LC 3835 Count Subarrays With Cost Less Than or Equal to K · combo
- LC 1438 Longest Continuous Subarray With Absolute Diff Less Than or Equal to Limit · constraint
- LC 2398 Maximum Number of Robots Within Budget · combo
- LC 2944 Minimum Number of Coins for Fruits · combo
- LC 3578 Count Partitions With Max-Min Difference at Most K · combo
- LC 3589 Count Prime-Gap Balanced Subarrays · combo
- LC 3420 Count Non-Decreasing Subarrays After K Operations · combo


## The hook

The volunteers' sign-up sheet lives in the old system as a chain: each record points to the next, in the order people signed up, 200,000 of them. The coordinator wants the chain in order of surname for the printed list. A row could be sorted by merge sort, cutting it in half by place number, but a chain has no place numbers: finding its middle means walking. Can merge sort work on a chain, cutting it with two walkers and merging the links as they are?
