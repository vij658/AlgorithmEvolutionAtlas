---
stop: kth-smallest-in-sorted-matrix
title: Kth smallest in sorted matrix
class: KthSmallestInSortedMatrix
builds_on: monotone-predicate search-sorted-2d-matrix-staircase
ideas: I-A0075
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The freight company's rate card has 2,000 weights down the side and 2,000 distances across the top: four million prices, each one at least the price to its left and the price above it. The board wants the middle price of the whole card, the two millionth from the cheapest, to set the standard charge that every customer will pay next year. The figure goes into the annual plan for every depot, which the finance team sends to the printer on Monday morning.

## In hand

From stop 49 (monotone predicate) the halving search on a yes-or-no question that turns from no to yes once. From stop 324 (staircase search) the walk from one corner of a grid sorted along rows and columns, moving one row or one column at each step.

## First try

Copy all four million prices off the card into one long row, sort the row from cheapest to dearest, and read off the two millionth price counted from the cheap end.

## The wall

Copying alone reads all 4,000,000 prices and needs room for all of them, before the sort even starts. A bigger card grows with the square of its side, though the card is already sorted along every row and down every column.

## The turn

Ask a yes-or-no question about a price v: are at least two million prices at or below v? It turns from no to yes once as v grows, so halve the range of prices. To answer it, walk the staircase from the bottom-left corner: move right when the price fits, counting the whole column above it, and up when it does not. Each answer takes at most 4,000 steps. The whole search reads 53,029 prices and finds 4,605.

## The tool

```java
import java.util.Arrays;

public class KthSmallestInSortedMatrix {
    public static long looks;                            // boxes read, so we can count the work

    // The first try: copy every rate off the card into one row, sort it, and read the k-th.
    public static int kthBySorting(int[][] g, int k) {
        int n = g.length, m = g[0].length;
        int[] all = new int[n * m];
        for (int r = 0; r < n; r++) for (int c = 0; c < m; c++) { all[r * m + c] = g[r][c]; looks++; }
        Arrays.sort(all);
        return all[k - 1];
    }

    // How many rates are at or below v: walk the staircase from the bottom-left corner. Moving right while
    // the rate is small enough, up when it is too big; every column passed adds the rows above and here.
    public static long countAtOrBelow(int[][] g, long v) {
        int r = g.length - 1, c = 0;
        long count = 0;
        while (r >= 0 && c < g[0].length) {
            looks++;
            if (g[r][c] <= v) { count += r + 1; c++; } else r--;
        }
        return count;
    }

    // The turn: ask "are at least k rates at or below v?", which turns from no to yes once as v grows,
    // and halve the range of rates until the first yes. That rate is on the card and is the k-th.
    public static int kth(int[][] g, int k) {
        long lo = g[0][0], hi = g[g.length - 1][g[0].length - 1];
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (countAtOrBelow(g, mid) >= k) hi = mid; else lo = mid + 1;
        }
        return (int) lo;
    }

    // The same question for the times table of m rows and n columns, where row i at or below v holds
    // the smaller of v / i and n entries.
    public static int kthInTable(int m, int n, int k) {
        int lo = 1, hi = m * n;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            long count = 0;
            for (int i = 1; i <= m; i++) count += Math.min(mid / i, n);
            if (count >= k) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 378: [[1,5,9],[10,11,13],[12,13,15]], k = 8 gives 13; [[-5]], k = 1 gives -5.
        int[][] small = {{1, 5, 9}, {10, 11, 13}, {12, 13, 15}};
        assert kth(small, 8) == 13 && kthBySorting(small, 8) == 13 && kth(new int[][] {{-5}}, 1) == -5;
        // LC 668: in the 3 by 3 times table the 5th smallest is 3; in 2 by 3 the 6th is 6.
        assert kthInTable(3, 3, 5) == 3 && kthInTable(2, 3, 6) == 6;
        for (long seed = 1; seed <= 20; seed++) {
            int[][] g = SearchSorted2dMatrixStaircase.rateCard(30, 40, seed);
            for (int k = 1; k <= 1200; k += 37) assert kth(g, k) == kthBySorting(g, k);
        }
        int[][] card = SearchSorted2dMatrixStaircase.rateCard(2_000, 2_000, 2026L);
        int k = 2_000_000;
        looks = 0; int slow = kthBySorting(card, k); long copied = looks;
        looks = 0; int fast = kth(card, k); long walked = looks;
        assert slow == fast;
        assert fast == 4_605 && copied == 4_000_000 && walked == 53_029;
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
| The rate card | search-sorted-2d-matrix-staircase | `SearchSorted2dMatrixStaircase.rateCard` |
| First try: copy and sort | new | `KthSmallestInSortedMatrix.kthBySorting` |
| Count prices at or below v on the staircase | new | `KthSmallestInSortedMatrix.countAtOrBelow` |
| Halve the price range | new | `KthSmallestInSortedMatrix.kth` |
| The same on a times table | new | `KthSmallestInSortedMatrix.kthInTable` |

## What it costs

Rows plus columns for each count, times the number of halvings of the price range, and no copy of the card at all, only a few numbers.

## Where it came from

Searching on the value and counting with a staircase walk is a common technique for sorted grids with no single first source [label: folklore].

## Unlocked

- LC 378 Kth Smallest Element in a Sorted Matrix · anchor
- LC 668 Kth Smallest Number in Multiplication Table · combo
- LC 786 K-th Smallest Prime Fraction · combo

## The hook

The phone exchange prints its directory of extensions 1 to 1,000,000 in the order the old card files sort them, as text: 1, 10, 100, 1000, and so on. Next year the exchange plans a billion extensions, and someone needs just the 123,456,789th entry. Sorting a billion texts to find one is hopeless. Is there a way?
