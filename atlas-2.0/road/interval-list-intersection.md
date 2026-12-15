---
stop: interval-list-intersection
title: Interval list intersection
class: IntervalListIntersection
builds_on: recursion
ideas: I-A0032
borrows:
status: draft
date: 2026-12-15
---

## The scene

Next morning the volunteers' office compares rotas. Ana and Ben each kept a list of the stretches they were on duty last year, counted in hours from the first hour of January: 423 stretches for Ana, 431 for Ben, each list in order, no stretch overlapping another in the same list. The insurer wants every stretch when both were on duty at once. The office also has to work out how much ground two marquees cover, and find Ana and Ben a 90-minute slot next week to plan the next raffle.


## In hand

From Recursion we have `Recursion.mergeSort`, and the merge at its heart: a finger in each of two sorted rows, always taking from the row whose current item comes first, so that one walk handles both rows. We can compare two numbers and take the larger or smaller of them.


## First try

Take each of Ana's stretches and hold it against each of Ben's. Two stretches share the time from the later of their starts to the earlier of their ends, if that start is not after that end. Write down every shared stretch found.


## The wall

It finds the 228 shared stretches. But it holds every one of Ana's 423 stretches against every one of Ben's 431, which is 182,313 comparisons, when most pairs are months apart. The lists are in order, and the first try never uses that: a stretch of Ana's in March is still held against Ben's stretches in November.


## The turn

Keep one finger on Ana's list and one on Ben's, as a merge does. Write down the overlap of the two current stretches, if they have one. Then move on from the stretch that ends first. It cannot meet anything later in the other list, because everything there starts later still, and the stretch that ends later may yet meet the next one.

One walk of the two lists, 853 steps, gives the same 228 shared stretches, 459 hours in all. On a small case, Ana on duty from 9 to 11 and from 14 to 17, Ben from 10 to 15 and from 16 to 20, the walk gives 10 to 11, 14 to 15 and 16 to 17.

The marquees are the same idea twice. One covers 30 m by 12 m, the other 25 m by 15 m, set 20 m along and 5 m back. Their widths overlap by 10 m and their depths by 7 m, so they share 70 square metres, and together they cover 360 plus 375 less 70, which is 665 square metres.

The free slots for next week come in any order, so sort each list by start first, packing start and end into one number for `mergeSort`. Then walk both with two fingers and stop at the first overlap at least 90 minutes long: Monday from 10:00 to 11:30, found in 3 steps.


## The tool

```java
public class IntervalListIntersection {

    public static long steps;                            // pairs compared or finger moves

    // The overlap of two stretches [s1, e1] and [s2, e2], or null if they don't meet.
    public static int[] overlap(int[] a, int[] b) {
        int start = Math.max(a[0], b[0]);
        int end = Math.min(a[1], b[1]);
        return start <= end ? new int[]{start, end} : null;
    }

    // The first try: compare every stretch of one rota with every stretch of the other.
    public static int[][] sharedByTryingAll(int[][] a, int[][] b) {
        int[][] out = new int[a.length + b.length][];
        int found = 0;
        for (int[] x : a)
            for (int[] y : b) {
                steps++;
                int[] o = overlap(x, y);
                if (o != null) out[found++] = o;
            }
        return trim(out, found);
    }

    // The turn: a finger in each sorted list. Write down the overlap of the two current
    // stretches, then move on from the one that ends first: it can meet nothing later.
    public static int[][] shared(int[][] a, int[][] b) {
        int[][] out = new int[a.length + b.length][];
        int found = 0, i = 0, j = 0;
        while (i < a.length && j < b.length) {
            steps++;
            int[] o = overlap(a[i], b[j]);
            if (o != null) out[found++] = o;
            if (a[i][1] < b[j][1]) i++;
            else j++;
        }
        return trim(out, found);
    }

    // The ground two rectangles cover together: both areas, less the overlap counted twice.
    // The overlap is the overlap of their widths times the overlap of their depths.
    public static long groundCovered(int[] r1, int[] r2) {
        long area1 = (long) (r1[2] - r1[0]) * (r1[3] - r1[1]);
        long area2 = (long) (r2[2] - r2[0]) * (r2[3] - r2[1]);
        int[] across = overlap(new int[]{r1[0], r1[2]}, new int[]{r2[0], r2[2]});
        int[] deep = overlap(new int[]{r1[1], r1[3]}, new int[]{r2[1], r2[3]});
        long both = across == null || deep == null ? 0 : (long) (across[1] - across[0]) * (deep[1] - deep[0]);
        return area1 + area2 - both;
    }

    // Free slots arrive in any order: sort them by start (start and end packed into one number),
    // then walk both lists with two fingers to the first shared stretch at least `need` long.
    public static int[] firstSharedSlot(int[][] freeA, int[][] freeB, int need) {
        int[][] a = sortByStart(freeA), b = sortByStart(freeB);
        int i = 0, j = 0;
        while (i < a.length && j < b.length) {
            steps++;
            int[] o = overlap(a[i], b[j]);
            if (o != null && o[1] - o[0] >= need) return new int[]{o[0], o[0] + need};
            if (a[i][1] < b[j][1]) i++;
            else j++;
        }
        return null;
    }

    public static int[][] sortByStart(int[][] slots) {
        int[] packed = new int[slots.length];
        for (int k = 0; k < slots.length; k++) packed[k] = slots[k][0] * 20_000 + slots[k][1];
        int[] sorted = Recursion.mergeSort(packed);
        int[][] out = new int[slots.length][];
        for (int k = 0; k < slots.length; k++) out[k] = new int[]{sorted[k] / 20_000, sorted[k] % 20_000};
        return out;
    }

    static int[][] trim(int[][] rows, int n) {
        int[][] out = new int[n][];
        for (int k = 0; k < n; k++) out[k] = rows[k];
        return out;
    }

    // ---- the checks (not part of the tool)

    static long seed = 986_2026L;

    static int next(int bound) {
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        return (int) ((seed >>> 33) % bound);
    }

    static int[][] rota(int hours) {
        int[][] out = new int[hours][];
        int n = 0, t = next(20);
        while (true) {
            int len = 2 + next(7);
            if (t + len >= hours) break;
            out[n++] = new int[]{t, t + len};
            t += len + 1 + next(30);
        }
        return trim(out, n);
    }

    public static void selfCheck() {
        int[][] ana = rota(8_760), ben = rota(8_760);
        steps = 0;
        int[][] slow = sharedByTryingAll(ana, ben);
        long slowSteps = steps;
        steps = 0;
        int[][] fast = shared(ana, ben);
        long fastSteps = steps;
        boolean same = slow.length == fast.length;
        long hours = 0;
        for (int k = 0; k < fast.length; k++) {
            same &= slow[k][0] == fast[k][0] && slow[k][1] == fast[k][1];
            hours += fast[k][1] - fast[k][0];
        }
        int[][] tiny = shared(new int[][]{{9, 11}, {14, 17}}, new int[][]{{10, 15}, {16, 20}});

        long ground = groundCovered(new int[]{0, 0, 30, 12}, new int[]{20, 5, 45, 20});

        int[][] freeA = new int[60][], freeB = new int[60][];
        for (int k = 0; k < 60; k++) {
            int day = k % 7, at = 480 + 15 * next(40);
            freeA[k] = new int[]{day * 1_440 + at, day * 1_440 + at + 30 + 15 * next(6)};
            day = next(7);
            at = 480 + 15 * next(40);
            freeB[k] = new int[]{day * 1_440 + at, day * 1_440 + at + 30 + 15 * next(6)};
        }
        steps = 0;
        int[] slot = firstSharedSlot(freeA, freeB, 90);
        long slotSteps = steps;

        assert ana.length == 423 && ben.length == 431 && fast.length == 228 && same && hours == 459;
        assert slowSteps == 182_313 && fastSteps == 853;
        assert tiny.length == 3 && tiny[0][0] == 10 && tiny[0][1] == 11 && tiny[1][0] == 14 && tiny[1][1] == 15;
        assert tiny[2][0] == 16 && tiny[2][1] == 17;
        assert ground == 665;
        assert slot != null && slot[0] == 600 && slot[1] == 690 && slotSteps == 3;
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
| The overlap of two stretches | new | `IntervalListIntersection.overlap` |
| The first try: every pair | new | `IntervalListIntersection.sharedByTryingAll` |
| A finger in each list, move the one that ends first | new | `IntervalListIntersection.shared` |
| Ground covered by two rectangles | new | `IntervalListIntersection.groundCovered` |
| Sort the free slots by start | recursion | `Recursion.mergeSort` |
| Slots sorted, start and end kept together | new | `IntervalListIntersection.sortByStart` |
| The first shared slot long enough | new | `IntervalListIntersection.firstSharedSlot` |


## What it costs

Each step moves one finger forward, so the walk costs at most the two lengths added together, and the answer can never hold more stretches than that either. Lists that arrive unsorted cost a sort first, about n log n, and the walk is still one pass after it.


## Where it came from

Intersecting two sorted lists by advancing whichever item ends first is the merge step of merge sort applied to intervals, and it has no known inventor. Calendar software uses it to find common free time. [label: folklore]

Computing the area of a union of rectangles by adding areas and subtracting overlaps is the two-set case of inclusion-exclusion. [label: folklore]


## Unlocked

- LC 986 Interval List Intersections · anchor
- LC 223 Rectangle Area · structure
- LC 1868 Product of Two Run-Length Encoded Arrays · structure
- LC 1229 Meeting Scheduler · constraint


## The hook

The raffle ledger shows money in and money out as one list: gifts are positive numbers and refunds negative, 20,000 of each, mixed together in the order they happened. The auditor wants them laid out alternately, a gift then a refund, keeping each kind in its original order. Can one pass over the ledger put every entry straight into its place?
