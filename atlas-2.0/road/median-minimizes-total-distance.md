---
stop: median-minimizes-total-distance
title: Median minimizes total distance
class: MedianMinimizesTotalDistance
builds_on: recursion
ideas: I-W0034
borrows:
status: draft
date: 2026-12-15
---

## The scene

After the photo, all 2,000 volunteers will walk to one spot on the path to collect a gift bag from a table, and then walk back. The path runs straight from the stage, and the volunteers stand between 0 and 1,924 metres along it, most of them near the stage, where the food was. The organisers want to put the table where the total walking is shortest, because the gift bags are heavy and some volunteers are elderly. The question also comes up on the car park, where people walk along the rows and columns of a grid of parking bays.


## In hand

From Recursion we have `Recursion.mergeSort`, which puts the positions in order. And from the earliest acts we have subtraction: the walk from position x to the table at s is the larger minus the smaller, and the total walk is a sum of such differences.


## First try

Try every spot from the nearest volunteer to the farthest, one metre apart, add up everyone's walk to it, and keep the spot with the smallest total. A quicker guess is the average position, the balance point of the crowd, 497 metres from the stage.


## The wall

Trying every spot is right, but it adds 3,850,000 distances for 1,925 spots, and a longer path or a finer step makes it worse. The average is quick and wrong: a table at 497 metres makes the total walk 722,064 metres. A few volunteers far down the path pull the average towards them, though they are only a few.


## The turn

Think about moving the table one metre further from the stage. Everyone beyond it walks one metre less; everyone at or before it walks one metre more. So the move helps exactly when more people are beyond the table than before it, and hurts when fewer are. Keep moving while more are ahead. The moving stops at the person in the middle of the sorted positions, with as many on one side as the other: the median.

Sorted, the 1,000th position is 371 metres, and a table there makes the total walk 694,770 metres, the same spot that trying every spot found, without trying any. Moving it a metre either way makes the total 694,772. How far the far volunteers stand does not matter, only how many there are on each side, which is why the average was led astray.

On the car park, walking along rows and columns, the walk in one direction does not depend on the other, so take the median row and the median column separately.


## The tool

```java
public class MedianMinimizesTotalDistance {
    public static long steps;                            // distances added

    // Where the 2,000 volunteers stand along the path, in metres from the stage: most of them near the stage.
    public static int[] positions(int n) {
        int[] p = new int[n];
        long x = 41;
        for (int i = 0; i < n; i++) {
            x = x * 48_271 % 2_147_483_647;
            p[i] = (int) ((x % 1_000) * (x / 1_000 % 1_000) / 500);
        }
        return p;
    }

    public static long totalWalk(int[] p, long spot) {
        long t = 0;
        for (int x : p) { steps++; t += Math.abs(x - spot); }
        return t;
    }

    // The first try: try every spot from the nearest volunteer to the farthest and keep the best.
    public static long bestSpotByTrying(int[] p) {
        int lo = p[0], hi = p[0];
        for (int x : p) { lo = Math.min(lo, x); hi = Math.max(hi, x); }
        long best = lo, bestWalk = Long.MAX_VALUE;
        for (long s = lo; s <= hi; s++) {
            long w = totalWalk(p, s);
            if (w < bestWalk) { bestWalk = w; best = s; }
        }
        return best;
    }

    public static long averageSpot(int[] p) {
        long sum = 0;
        for (int x : p) sum += x;
        return Math.round((double) sum / p.length);
    }

    // The turn: moving the spot one metre towards the far end shortens the walk of everyone beyond it and lengthens
    // the walk of everyone before it. So keep moving while more people are ahead than behind: stop at the middle
    // person once the positions are sorted.
    public static long bestSpot(int[] p) {
        int[] s = Recursion.mergeSort(p);
        return s[(s.length - 1) / 2];
    }

    // Best meeting point on a grid, walking along streets: the rows and the columns are separate questions.
    public static long bestGridWalk(int[][] people) {
        int[] r = new int[people.length], c = new int[people.length];
        for (int i = 0; i < people.length; i++) { r[i] = people[i][0]; c[i] = people[i][1]; }
        return totalWalk(r, bestSpot(r)) + totalWalk(c, bestSpot(c));
    }

    // Minimum Moves to Equal Array Elements II: each move adds or takes 1 from one number.
    public static long movesToEqual(int[] nums) {
        return totalWalk(nums, bestSpot(nums));
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert movesToEqual(new int[]{1, 2, 3}) == 2 && movesToEqual(new int[]{1, 10, 2, 9}) == 16;
        assert bestGridWalk(new int[][]{{0, 0}, {0, 4}, {2, 2}}) == 6;
        int[] p = positions(2_000);
        steps = 0;
        long tried = bestSpotByTrying(p);
        long trying = steps;
        long median = bestSpot(p);
        long avg = averageSpot(p);
        assert tried == 371 && trying == 3_850_000 && median == 371 && totalWalk(p, median) == 694_770;
        assert avg == 497 && totalWalk(p, avg) == 722_064 && totalWalk(p, median + 1) == 694_772 && totalWalk(p, median - 1) == 694_772;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Where the volunteers stand | new | `MedianMinimizesTotalDistance.positions` |
| Everyone's walk to one spot | new | `MedianMinimizesTotalDistance.totalWalk` |
| The first try: every spot in turn | new | `MedianMinimizesTotalDistance.bestSpotByTrying` |
| The guess: the average position | new | `MedianMinimizesTotalDistance.averageSpot` |
| Sort the positions | recursion | `Recursion.mergeSort` |
| The middle person of the sorted positions | new | `MedianMinimizesTotalDistance.bestSpot` |
| On a grid: median row and median column | new | `MedianMinimizesTotalDistance.bestGridWalk` |
| Moves to make all numbers equal | new | `MedianMinimizesTotalDistance.movesToEqual` |


## What it costs

Sorting costs about n log2 n comparisons, and the total walk one more pass: for 2,000 volunteers about 20,000 comparisons and 2,000 additions, against 3,850,000 for trying every spot. Finding the middle without a full sort is possible, but the sort is the simple way and fast enough.


## Where it came from

That the median minimises the sum of absolute distances was known to Laplace, who used it for fitting by least absolute deviations; the result is standard in statistics. [label: documented] [src: S. M. Stigler, The History of Statistics, Harvard University Press, 1986, chapter 1]

Using it to place one meeting point on a line or a street grid is a common exercise with no known first user. [label: folklore]


## Unlocked

- LC 462 Minimum Moves to Equal Array Elements II · anchor
- LC 4121 Minimum Cost to Make All Array Elements Equal · structure
- LC 2033 Minimum Operations to Make a Uni-Value Grid · constraint
- LC 2448 Minimum Cost to Make Array Equal · constraint
- LC 1703 Minimum Adjacent Swaps for K Consecutive Ones · combo
- LC 2967 Minimum Cost to Make Array Equalindromic · combo
- LC 296 Best Meeting Point · combo
- LC 3086 Minimum Moves to Pick K Ones · combo
- LC 1478 Allocate Mailboxes · combo
- LC 2607 Make K-Subarray Sums Equal · structure
- LC 3189 Minimum Moves to Get a Peaceful Board · structure


## The hook

While the bags are handed out, a volunteer who teaches maths sets a puzzle for the children: take any number, halve it if it is even, otherwise triple it and add one, and repeat. Seven becomes 22, 11, 34, 17 and on, and seems always to reach 1 in the end. The children want to know which starting number below a thousand takes the most steps. How do you count those steps, and can each count reuse what an earlier one found?
