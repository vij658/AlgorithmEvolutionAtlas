---
stop: shortest-subarray-with-sum-at-least
title: Shortest subarray with sum at least K
class: ShortestSubarrayWithSumAtLeast
builds_on: prefix-sum-array sliding-window-maximum-monotonic-deq
ideas: I-A0166
borrows:
status: draft
date: 2026-12-15
---

## The scene

The course setters want a hill prize: the fastest time up the shortest stretch of the race course that climbs at least 150 metres. Their survey lists the height change of each of 5,000 segments, in metres, in order along the course. The course rolls, so some segments rise and some fall, and a stretch can dip in the middle and still climb overall. A mountain ultra the office also times has a GPS log of a million segments, and its organisers want the shortest stretch climbing 250 metres.


## In hand

- **Prefix sum array** (`PrefixSumArray`): one row of running totals, with box 0 holding 0, so the sum of any stretch is one subtraction of two boxes.
- **Sliding window maximum** (`SlidingWindowMaximumMonotonicDeq`): keep only the candidates that could still win, in a deque, dropping the hopeless ones from the back and the expired ones from the front.
- Through it, **deque** (`StopDeque`): a row used at both ends, pushed and popped at the front and at the back.


## First try

From each segment, add the next segments one by one until the climb reaches 150 metres, and keep the shortest such run. The usual shrinking window cannot be used: with falls in the list, dropping a segment from the left can make the climb larger, not smaller.


## The wall

A start at the top of a long descent has to walk far before the climb reaches 150 metres, so the work grows with the course length times the length of a hill. The race course took 2,562,313 looks. On the million-segment ultra log the same walk took over 13 billion looks in a trial run, which is why the check below leaves it out.


## The turn

The climb from segment i up to segment j-1 is total[j] minus total[i]. Walk j forward and keep a deque of earlier positions whose totals rise from front to back. At the front: while total[j] beats the front's total by at least 150, that start has found its shortest climb, because any later end is longer, so record it and drop it. At the back: an earlier position whose total is at least total[j] can never be the best start again, since j is lower and later, so drop it before adding j. Each position enters and leaves once.


## The tool

```java
public class ShortestSubarrayWithSumAtLeast {
    public static long looks;                            // running totals compared

    // The survey: height change in metres for each segment of the course, rising and falling in long rolling hills.
    public static int[] heightChanges(int segments, long seed) {
        int[] h = new int[segments];
        long x = seed;
        for (int i = 0; i < segments; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int trend = (i / 400) % 2 == 0 ? 2 : -2;      // 400 segments up, 400 down, again and again
            h[i] = trend + (int) ((x >>> 33) % 13) - 6;
        }
        return h;
    }

    // The first try: from every start, add segments until the climb reaches k, and keep the shortest. With falls in
    // the list, a run that fails can still succeed later, so each start may walk far.
    public static int shortestByWalking(int[] h, long k) {
        int best = -1;
        for (int i = 0; i < h.length; i++) {
            long climb = 0;
            for (int j = i; j < h.length; j++) {
                looks++;
                climb += h[j];
                if (climb >= k) { if (best < 0 || j - i + 1 < best) best = j - i + 1; break; }
            }
        }
        return best;
    }

    // The turn: the climb from segment i to segment j-1 is total[j] - total[i]. Walk j forward, keeping a deque of
    // earlier positions whose totals rise from front to back.
    // Front: while total[j] beats the front's total by k, the front has found its shortest climb (any later j is
    // longer), so record it and drop it. Back: an earlier position whose total is at least total[j] is never the
    // best start again, since j is lower and later, so drop it before adding j.
    public static int shortest(int[] h, long k) {
        long[] total = PrefixSumArray.prefixes(h);
        int[] d = StopDeque.newDeque(total.length);
        int best = -1;
        for (int j = 0; j < total.length; j++) {
            while (StopDeque.size(d) > 0 && total[j] - total[StopDeque.peekFront(d)] >= k) {
                looks++;
                int i = StopDeque.popFront(d);
                if (best < 0 || j - i < best) best = j - i;
            }
            while (StopDeque.size(d) > 0 && total[StopDeque.peekBack(d)] >= total[j]) { looks++; StopDeque.popBack(d); }
            looks++;
            StopDeque.pushBack(d, j);
        }
        return best;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert shortest(new int[] {1}, 1) == 1 && shortest(new int[] {1, 2}, 4) == -1 && shortest(new int[] {2, -1, 2}, 3) == 3;
        assert shortest(new int[] {84, -37, 32, 40, 95}, 167) == 3;
        int[] small = {3, -5, 4, -1, 2, 6, -9, 7, 1};
        for (int k = -3; k <= 12; k++) assert shortest(small, k) == shortestByWalking(small, k);
        int[] course = heightChanges(5_000, 2026L);
        looks = 0;
        assert shortestByWalking(course, 150) == 42 && looks == 2_562_313;
        looks = 0;
        assert shortest(course, 150) == 42 && looks == 9_970;
        int[] ultra = heightChanges(1_000_000, 2027L);
        looks = 0;
        assert shortest(ultra, 250) == 66 && looks == 2_000_001;
        long all = 0;
        for (int v : course) all += v;
        assert PrefixSumArray.prefixes(course)[5_000] == all;
    }

    public static void main(String[] args) {
        int[] course = heightChanges(5_000, 2026L);
        looks = 0; int a = shortestByWalking(course, 150);
        System.out.println("race course, from every start: " + a + " segments climb 150 m, after " + looks + " looks");
        looks = 0; int b = shortest(course, 150);
        System.out.println("race course, totals in a rising deque: " + b + " after " + looks + " looks");
        int[] ultra = heightChanges(1_000_000, 2027L);
        looks = 0; int c = shortest(ultra, 250);
        System.out.println("mountain ultra log: " + c + " segments climb 250 m, after " + looks + " looks");
        selfCheck();
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Running totals of the height changes | prefix-sum-array | `PrefixSumArray.prefixes` |
| A row used at both ends | deque | `StopDeque.newDeque` |
| How many starts are waiting | deque | `StopDeque.size` |
| The oldest waiting start | deque | `StopDeque.peekFront` |
| Dropping a start that has found its climb | deque | `StopDeque.popFront` |
| The newest waiting start | deque | `StopDeque.peekBack` |
| Dropping a start that can never win | deque | `StopDeque.popBack` |
| Adding the new position | deque | `StopDeque.pushBack` |
| Walking from every start, for comparison | new | `ShortestSubarrayWithSumAtLeast.shortestByWalking` |
| The shortest climb by the rising deque | new | `ShortestSubarrayWithSumAtLeast.shortest` |
| The survey | new | `ShortestSubarrayWithSumAtLeast.heightChanges` |


## What it costs

Each position is pushed once and popped at most once, so the work is a few looks per segment: 9,970 for the race course instead of 2,562,313, and 2,000,001 for the million-segment ultra log, where the shortest climb of 250 metres is 66 segments. The memory is the row of running totals and a deque no longer than it.


## Where it came from

Finding the shortest stretch with sum at least K when items can be negative, by running totals in a rising deque, is a well-known programming exercise; I do not know who first published it. [label: unknown]

The front rule, that a start may be dropped once it has found a match because any later match is longer, is the kind of step contest programmers make without writing it down. [label: folklore]


## Unlocked

- LC 862 Shortest Subarray with Sum at Least K · anchor


## The hook

The registration desk keeps every entrant's name for the race. When a volunteer starts typing a name, the desk wants to show how many entrants begin with those letters, and later how many share a given name exactly. A trie already finds whether a name is there. Can each node of the trie also keep counts of the names passing through it and ending at it?
