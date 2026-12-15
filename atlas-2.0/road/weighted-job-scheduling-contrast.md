---
stop: weighted-job-scheduling-contrast
title: Weighted job scheduling contrast
class: WeightedJobSchedulingContrast
builds_on: fibonacci-with-memo upper-bound sort-the-row
ideas: I-A0605
borrows:
status: draft
date: 2026-12-15
---

## The scene

The new year brings 5,000 requests to hire the charity's hall, each with a start and an end, in hours of the year, and a fee from £50 to £2,000. Hires run from two hours to three days, and two hires cannot overlap, though one may start the hour another ends. The treasurer wants to accept the set of hires that earns the most. Last year's 22 requests for the spring fair weekend are a small trial run.


## In hand

From Fibonacci with memo we have choose or skip: the street of houses where `FibonacciWithMemo.best` robs the most without taking two neighbours, each house either skipped or taken on top of the best answer two houses back. From Sort the row we have `SortTheRow.sorted`, the library sort. From Upper bound we have `UpperBound.upperBound`, the first place in a sorted row holding more than a value.


## First try

Take the hire with the highest fee, then the next highest that doesn't clash with anything taken, and so on down the list. When greed fails, choose or skip every hire in turn and keep the best total, trying both choices at every hire.


## The wall

Greed is wrong: on the spring fair's 22 requests it earns £12,350, while the best set earns £13,750, because one large fee blocked two smaller ones worth more together. For the whole year greed gets £533,850. Choosing or skipping every hire finds the true best for the 22 requests, but takes 38,493 calls, and each extra request roughly doubles that: 5,000 requests are out of reach.


## The turn

Sort the hires by when they end. Then ask, for the first k hires, the most they can earn, best[k]. Hire k is either skipped, so best[k + 1] is best[k], or taken, and then every other hire taken must end by its start. Those hires are a front stretch of the sorted list, so the most they can earn is already in the table: best[p], where p counts the hires ending by its start. Take the larger of the two.

This is the street of houses with one change: the last neighbour that fits is no longer always two back. For back-to-back one-hour slots where neighbours clash, it is, and the table gives the same £1,350 as `FibonacciWithMemo.best` on fees 300, 50, 200, 450, 100, 100, 600 and 50.

Finding p by walking back from hire k costs 102,994 steps over the year, because hires here last at most three days; a week-long residency would make the walk long. The ends are sorted, so p is the upper bound of the start among them: 61,762 looks in all, about a dozen per hire however long the hires are. The best year earns £769,550, the same as the walk, and £235,700 more than greed.


## The tool

```java
public class WeightedJobSchedulingContrast {

    public static long steps;                            // hires looked at

    // A hire is {start, end, fee} in hours of the year; two hires clash unless one ends
    // at or before the other starts.

    // A first try: take the highest fee first, then the next highest that fits, and so on.
    public static long greedyByFee(int[][] hires) {
        int n = hires.length;
        boolean[] taken = new boolean[n], used = new boolean[n];
        long total = 0;
        for (int round = 0; round < n; round++) {
            int best = -1;
            for (int i = 0; i < n; i++) if (!used[i] && (best < 0 || hires[i][2] > hires[best][2])) best = i;
            used[best] = true;
            boolean fits = true;
            for (int i = 0; i < n && fits; i++) {
                steps++;
                if (taken[i] && hires[i][0] < hires[best][1] && hires[best][0] < hires[i][1]) fits = false;
            }
            if (fits) { taken[best] = true; total += hires[best][2]; }
        }
        return total;
    }

    // Choose or skip every hire, in order of end, with nothing remembered.
    public static long bestByTrying(int[][] byEnd, int i, int freeFrom) {
        steps++;
        if (i == byEnd.length) return 0;
        long skip = bestByTrying(byEnd, i + 1, freeFrom);
        if (byEnd[i][0] < freeFrom) return skip;
        return Math.max(skip, byEnd[i][2] + bestByTrying(byEnd, i + 1, byEnd[i][1]));
    }

    // Sort the hires by end: end and place packed into one number for the library sort.
    public static int[][] sortedByEnd(int[][] hires) {
        int[] packed = new int[hires.length];
        for (int i = 0; i < hires.length; i++) packed[i] = hires[i][1] * 10_000 + i;
        int[] order = SortTheRow.sorted(packed);
        int[][] out = new int[hires.length][];
        for (int k = 0; k < hires.length; k++) out[k] = hires[order[k] % 10_000];
        return out;
    }

    // The turn with a walk back: best[k] is the most the first k hires (by end) can earn. Hire k is
    // skipped, or taken on top of the best of the hires that end by its start, found by walking back.
    public static long bestByWalkingBack(int[][] byEnd) {
        int n = byEnd.length;
        long[] best = new long[n + 1];
        for (int k = 0; k < n; k++) {
            int p = k;
            while (p > 0 && byEnd[p - 1][1] > byEnd[k][0]) { p--; steps++; }
            best[k + 1] = Math.max(best[k], byEnd[k][2] + best[p]);
        }
        return best[n];
    }

    // The turn: the ends are sorted, so the hires that end by a start are a front stretch,
    // and the upper bound of the start among the ends says how long it is.
    public static long best(int[][] byEnd) {
        int n = byEnd.length;
        int[] ends = new int[n];
        for (int k = 0; k < n; k++) ends[k] = byEnd[k][1];
        long[] best = new long[n + 1];
        for (int k = 0; k < n; k++) {
            int p = UpperBound.upperBound(ends, byEnd[k][0]);
            best[k + 1] = Math.max(best[k], byEnd[k][2] + best[p]);
        }
        return best[n];
    }

    // The contrast: back-to-back one-hour slots where neighbours clash. The last hire that fits
    // is always two back, which is the street of houses from Fibonacci with memo.
    public static long bestOfAdjacentSlots(int[] fees) {
        return FibonacciWithMemo.best(fees);
    }

    // ---- the checks (not part of the tool)

    static long seed = 1235_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    static int[][] requests(int n, int hours) {
        int[][] r = new int[n][];
        for (int i = 0; i < n; i++) {
            int start = next(hours - 72), length = 2 + next(71);
            r[i] = new int[]{start, start + length, 50 * (1 + next(40))};
        }
        return r;
    }

    public static void selfCheck() {
        int[][] small = requests(22, 400);
        steps = 0;
        long smallGreedy = greedyByFee(small);
        steps = 0;
        long smallTrying = bestByTrying(sortedByEnd(small), 0, 0);
        long tryingSteps = steps;
        long smallBest = best(sortedByEnd(small));

        int[][] year = requests(5_000, 8_760);
        steps = 0;
        long yearGreedy = greedyByFee(year);
        int[][] byEnd = sortedByEnd(year);
        steps = 0;
        long walked = bestByWalkingBack(byEnd);
        long walkSteps = steps;
        UpperBound.looks = 0;
        long fast = best(byEnd);
        long looks = UpperBound.looks;

        int[] slots = {300, 50, 200, 450, 100, 100, 600, 50};
        long adjacent = bestOfAdjacentSlots(slots);
        int[][] asHires = new int[slots.length][];
        for (int i = 0; i < slots.length; i++) asHires[i] = new int[]{i, i + 2, slots[i]};
        long adjacentAsHires = best(asHires);

        assert smallGreedy == 12_350 && smallTrying == 13_750 && smallBest == 13_750 && tryingSteps == 38_493;
        assert yearGreedy == 533_850 && walked == 769_550 && fast == 769_550;
        assert walkSteps == 102_994 && looks == 61_762;
        assert adjacent == 1_350 && adjacentAsHires == 1_350;               // slots 0, 3 and 6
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
| The first try: highest fee first | new | `WeightedJobSchedulingContrast.greedyByFee` |
| Choose or skip, nothing remembered | new | `WeightedJobSchedulingContrast.bestByTrying` |
| Sort the hires by end | new | `WeightedJobSchedulingContrast.sortedByEnd` |
| The library sort | sort-the-row | `SortTheRow.sorted` |
| The table, last fitting hire by walking back | new | `WeightedJobSchedulingContrast.bestByWalkingBack` |
| The table, last fitting hire by upper bound | new | `WeightedJobSchedulingContrast.best` |
| The first end after a start | upper-bound | `UpperBound.upperBound` |
| Neighbours clash: the street of houses | new | `WeightedJobSchedulingContrast.bestOfAdjacentSlots` |
| Choose or skip with a memo | fibonacci-with-memo | `FibonacciWithMemo.best` |


## What it costs

Sorting costs about n log n, and each hire then costs one upper bound, about log n looks, and one comparison, so the whole schedule costs about n log n. Choosing or skipping without the table doubles with every hire. Walking back instead of the upper bound costs as many steps as there are overlapping hires behind each one.


## Where it came from

Weighted interval scheduling by sorting on finish time and combining a table with a search for the last compatible interval is the standard dynamic programming example in textbooks such as Kleinberg and Tardos. [label: documented] [src: J. Kleinberg and É. Tardos, Algorithm Design, Addison-Wesley, 2005, section 6.1]


## Unlocked

- LC 1235 Maximum Profit in Job Scheduling · anchor
- LC 2008 Maximum Earnings From Taxi · structure
- LC 1751 Maximum Number of Events That Can Be Attended II · constraint
- LC 2830 Maximize the Profit as the Salesman · constraint
- LC 3414 Maximum Score of Non-overlapping Intervals · constraint


## The hook

The annual report needs a growth story. The charity has the number of new donors for each of its 240 months, and the editor wants the longest list of months, in order but not necessarily next to each other, in which every month beat the one before it on the list. Trying every list of months is hopeless. What does the best list ending at each month need to know about the months before it?
