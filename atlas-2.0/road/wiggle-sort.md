---
stop: wiggle-sort
title: Wiggle sort
class: WiggleSort
builds_on: recursion index-arithmetic
ideas: I-A0114
borrows:
status: draft
date: 2026-12-15
---

## The scene

For the end-of-year photo the 2,000 volunteers stand in one long curved row, and the photographer wants their heights to zigzag: the first person lower than the second, the second higher than the third, and so on, each strictly lower or higher than the person before, so every face shows between two shoulders. Heights run from 154 to 199 centimetres, and 970 of the volunteers are exactly 175, the height the uniform supplier used for the order. The four trustees, 175, 181, 168 and 175 centimetres, have a front row of their own with the same rule.


## In hand

From Recursion we have `Recursion.mergeSort`, which puts the heights in order with about n log2 n comparisons. From Index arithmetic we have dealing a row into places by arithmetic on their numbers: `IndexArithmetic.interleaveHalves` puts the first half into the even places and the second half into the odd ones, and `IndexArithmetic.reversed` turns a row end to end.


## First try

Walk along the row as people stand, and wherever two neighbours go the wrong way, swap them. Each swap fixes the pair in front of you without spoiling the pair behind, a trick that works when no two heights are equal. Then a second try: sort everyone, and deal the shorter half into the even places and the taller half into the odd places, each in order.


## The wall

The swapping walk leaves 418 places where the zigzag breaks, down from 1,244 in the row as people arrived: with 970 people of the same height, two of them keep ending up side by side, and a swap between equals fixes nothing. The second try works for the crowd, with no breaks, but the trustees break it. Sorted, they are 168, 175, 175 and 181, and dealt in order they stand 168, 175, 175, 181: the two people of 175 end up next to each other in the middle.


## The turn

The equal heights are the danger, and in sorted order they sit in one run. Dealt in order, the end of the short half and the start of the tall half both come from that run and land beside each other. So deal both halves from their tall ends instead. The short half, reversed, goes into the even places, and the tall half, reversed, into the odd places. Now the copies of a shared height that fall in the short half go to the front of the row and those in the tall half go to the back, as far apart as the row allows.

The trustees stand 175, 181, 168, 175, a proper zigzag. The crowd has no breaks either, starting 175, 199, 175, after 19,156 comparisons to sort. The rule fails only when one height is shared by more than half the row, and then no zigzag exists at all.


## The tool

```java
public class WiggleSort {
    // The heights of n volunteers in centimetres, 150 to 199, from a fixed rule: nearly half are exactly 175.
    public static int[] heights(int n) {
        int[] h = new int[n];
        long x = 31;
        for (int i = 0; i < n; i++) { x = x * 48_271 % 2_147_483_647; h[i] = x % 100 < 47 ? 175 : 150 + (int) (x / 10 % 50); }
        return h;
    }

    // Places where the zigzag breaks: lower, higher, lower... each must be strictly lower or higher than the last.
    public static int breaks(int[] row) {
        int b = 0;
        for (int i = 1; i < row.length; i++) {
            boolean up = i % 2 == 1;
            if (up ? row[i] <= row[i - 1] : row[i] >= row[i - 1]) b++;
        }
        return b;
    }

    // The first try: walk the line and swap any neighbours that go the wrong way.
    public static int[] bySwapping(int[] h) {
        int[] row = Recursion.copy(h);
        for (int i = 1; i < row.length; i++) {
            boolean up = i % 2 == 1;
            if (up ? row[i] < row[i - 1] : row[i] > row[i - 1]) { int t = row[i]; row[i] = row[i - 1]; row[i - 1] = t; }
        }
        return row;
    }

    // The second try: sort, then deal the shorter half into the even places and the taller half into the odd ones,
    // each in order.
    public static int[] byDealingInOrder(int[] h) {
        return IndexArithmetic.interleaveHalves(Recursion.mergeSort(h));
    }

    // The turn: sort, cut into a shorter half (the larger half when n is odd) and a taller half, and deal both
    // halves from their tallest end. Equal heights then land as far apart as they can.
    public static int[] wiggle(int[] h) {
        int[] s = Recursion.mergeSort(h);
        int n = s.length, m = (n + 1) / 2;
        int[] low = new int[m], high = new int[n - m];
        for (int i = 0; i < m; i++) low[i] = s[i];
        for (int i = m; i < n; i++) high[i - m] = s[i];
        low = IndexArithmetic.reversed(low);
        high = IndexArithmetic.reversed(high);
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = i % 2 == 0 ? low[i / 2] : high[i / 2];
        return out;
    }

    // Array With Elements Not Equal to Average of Neighbors: with all values different, any zigzag works, because
    // a value that is higher or lower than both neighbours cannot be their average.
    public static boolean noAverageOfNeighbours(int[] row) {
        for (int i = 1; i + 1 < row.length; i++) if (2 * row[i] == row[i - 1] + row[i + 1]) return false;
        return true;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert breaks(wiggle(new int[]{1, 5, 1, 1, 6, 4})) == 0 && breaks(wiggle(new int[]{1, 3, 2, 2, 3, 1})) == 0;
        assert breaks(byDealingInOrder(new int[]{1, 2, 2, 3})) == 1 && breaks(wiggle(new int[]{1, 2, 2, 3})) == 0;
        assert noAverageOfNeighbours(wiggle(new int[]{1, 2, 3, 4, 5})) && noAverageOfNeighbours(wiggle(new int[]{6, 2, 0, 9, 7}));
        int[] h = heights(2_000);
        Recursion.compares = 0;
        int[] w = wiggle(h);
        long compares = Recursion.compares;
        int[] sorted = Recursion.mergeSort(h);
        int c175 = 0;
        for (int x : h) if (x == 175) c175++;
        assert c175 == 970 && breaks(h) == 1_244 && breaks(bySwapping(h)) == 418;
        assert breaks(byDealingInOrder(h)) == 0 && breaks(w) == 0 && compares == 19_156;
        assert sorted[0] == 154 && sorted[1_999] == 199 && w[0] == 175 && w[1] == 199 && w[2] == 175;
        int[] trustees = {175, 181, 168, 175};
        assert breaks(byDealingInOrder(trustees)) == 1 && breaks(wiggle(trustees)) == 0;
        int[] t2 = wiggle(trustees);
        assert t2[0] == 175 && t2[1] == 181 && t2[2] == 168 && t2[3] == 175;
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The volunteers' heights | new | `WiggleSort.heights` |
| Count the places where the zigzag breaks | new | `WiggleSort.breaks` |
| The first try: swap neighbours that go the wrong way | new | `WiggleSort.bySwapping` |
| A copy of the row to work on | recursion | `Recursion.copy` |
| Sort the heights | recursion | `Recursion.mergeSort` |
| The second try: deal the halves in order | new | `WiggleSort.byDealingInOrder` |
| Short half to the even places, tall half to the odd | index-arithmetic | `IndexArithmetic.interleaveHalves` |
| Turn each half end to end | index-arithmetic | `IndexArithmetic.reversed` |
| Deal both halves from their tall ends | new | `WiggleSort.wiggle` |
| No one is the average of their neighbours | new | `WiggleSort.noAverageOfNeighbours` |


## What it costs

The sort costs about n log2 n comparisons, 19,156 for 2,000 heights, and the dealing one pass with one extra row. Faster ways exist that find the middle height without sorting and place people in a single pass, but the sort and deal is the one that is easy to see is right.


## Where it came from

Rearranging a row so it alternates lower and higher is a common programming exercise in two forms, with and without equal values allowed side by side; I do not know who first posed it. [label: unknown]

Dealing the sorted halves from their large ends so that equal values are kept apart is a known trick for the strict form, with no known first user. [label: folklore]


## Unlocked

- LC 324 Wiggle Sort II · constraint
- LC 1968 Array With Elements Not Equal to Average of Neighbors · anchor


## The hook

The photographer has one more request: one spot on the pavement where a tripod stands, and everyone in the row will walk to it after the photo to collect a gift bag. The volunteers stand at positions along a straight path, and the organisers want the spot that makes the total walking as short as possible. The average position sounds right. Is it, or does the answer lie somewhere else?
