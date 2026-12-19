---
stop: bubble-sort
title: Bubble sort
class: BubbleSort
builds_on: sort-the-row swap-two-boxes
ideas: I-A0081
borrows:
status: draft
date: 2026-12-16
---

## The scene

A warehouse shelf holds 5,000 parcels that should stand in the order of their numbers. The night shift put about 500 of them back a few places too early or too late. The robot arm that tidies the shelf can only swap two neighbouring parcels, and the manager wants to know how many passes along the shelf and how many swaps it will need before the morning pickers arrive, and the exact point at which the arm may safely stop and rest.


## In hand

From stop 17 (swap two boxes) swapping two boxes of a row in place. From stop 38 (sort the row) a sorted copy of a row to check any order against.


## First try

Pass along the whole shelf 4,999 times, each time swapping any two neighbours that are in the wrong order. After pass p the p largest parcels have reached their places, so 4,999 passes always finish.


## The wall

The shelf only needs 2,622 swaps, since every swap fixes exactly one pair in the wrong order, yet the full passes compare 24,990,001 neighbours. Almost every one of those passes reads a stretch of shelf that was already tidy long ago.


## The turn

Everything past the last swap of a pass is already in order and in its place, so the next pass stops there, and a pass with no swap ends the sort. On this shelf the arm stops after 13 passes and 59,803 comparisons, with the same 2,622 swaps. The swaps cannot be fewer: each one fixes one pair in the wrong order, and a neighbour swap can never fix two.


## The tool

```java
public class BubbleSort {
    public static long compares, swaps;                  // neighbours compared and neighbours swapped

    // The shelf: n parcels in order of their numbers, except that every so often a parcel was put back a
    // few places too early or too late.
    public static int[] shelf(int n, long seed) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i;
        long x = seed;
        for (int k = 0; k < n / 10; k++) {
            x = x * 0x5851F42D4C957F2DL + 1442695040888963407L;
            int i = (int) ((x >>> 33) % n), j = Math.min(n - 1, i + 1 + (int) ((x >>> 20) % 6));
            SwapTwoBoxes.swap(a, i, j);
        }
        return a;
    }

    // The first try: n - 1 passes along the whole row, each swapping any two neighbours in the wrong order.
    // After pass p the largest p parcels are in their places, so n - 1 passes always finish the job.
    public static void sortByFullPasses(int[] a) {
        for (int pass = 1; pass < a.length; pass++)
            for (int i = 0; i + 1 < a.length; i++) {
                compares++;
                if (a[i] > a[i + 1]) { SwapTwoBoxes.swap(a, i, i + 1); swaps++; }
            }
    }

    // The turn: everything past the last swap of a pass is already in order and in place, so the next pass
    // stops there, and a pass that makes no swap ends the sort.
    public static int sort(int[] a) {
        int passes = 0;
        for (int end = a.length - 1; end > 0; ) {
            int lastSwap = 0;
            for (int i = 0; i < end; i++) {
                compares++;
                if (a[i] > a[i + 1]) { SwapTwoBoxes.swap(a, i, i + 1); swaps++; lastSwap = i; }
            }
            passes++;
            end = lastSwap;
        }
        return passes;
    }

    // Minimum Swaps to Arrange a Binary Grid: row i needs at least n - 1 - i zeros at its end. Going down,
    // bubble up the nearest row below that has enough zeros, one neighbour swap at a time.
    public static int minSwaps(int[][] grid) {
        int n = grid.length;
        int[] zeros = new int[n];
        for (int r = 0; r < n; r++) {
            int z = 0;
            for (int c = n - 1; c >= 0 && grid[r][c] == 0; c--) z++;
            zeros[r] = z;
        }
        int moves = 0;
        for (int i = 0; i < n; i++) {
            int j = i;
            while (j < n && zeros[j] < n - 1 - i) j++;
            if (j == n) return -1;
            for (; j > i; j--) { SwapTwoBoxes.swap(zeros, j, j - 1); moves++; }
        }
        return moves;
    }

    // Check If String Is Transformable With Substring Sort Operations: sorting a stretch only lets a digit
    // move left past larger digits. So each digit of t, taken in order, must use the first unused copy of
    // that digit in s, and no smaller digit may still be waiting before it.
    public static boolean isTransformable(String s, String t) {
        int n = s.length();
        int[][] at = new int[10][n];
        int[] count = new int[10], next = new int[10];
        for (int i = 0; i < n; i++) { int d = s.charAt(i) - '0'; at[d][count[d]++] = i; }
        for (int i = 0; i < t.length(); i++) {
            int d = t.charAt(i) - '0';
            if (next[d] == count[d]) return false;
            int place = at[d][next[d]];
            for (int smaller = 0; smaller < d; smaller++)
                if (next[smaller] < count[smaller] && at[smaller][next[smaller]] < place) return false;
            next[d]++;
        }
        return true;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1536: [[0,0,1],[1,1,0],[1,0,0]] gives 3, [[0,1,1,0],[0,1,1,0],[0,1,1,0],[0,1,1,0]] gives -1.
        assert minSwaps(new int[][] {{0, 0, 1}, {1, 1, 0}, {1, 0, 0}}) == 3;
        assert minSwaps(new int[][] {{0, 1, 1, 0}, {0, 1, 1, 0}, {0, 1, 1, 0}, {0, 1, 1, 0}}) == -1;
        // LC 1585: 84532 to 34852 gives true, 34521 to 23415 gives true, 12345 to 12435 gives false.
        assert isTransformable("84532", "34852") && isTransformable("34521", "23415") && !isTransformable("12345", "12435");
        int[] few = {5, 1, 4, 2, 8};
        sort(few);
        assert few[0] == 1 && few[1] == 2 && few[2] == 4 && few[3] == 5 && few[4] == 8;
        for (long seed = 1; seed <= 20; seed++) {
            int[] a = shelf(50 + (int) seed, seed), b = a.clone(), c = SortTheRow.sorted(a);
            sortByFullPasses(a);
            sort(b);
            for (int i = 0; i < c.length; i++) assert a[i] == c[i] && b[i] == c[i];
        }
        int[] row = shelf(5_000, 2026L), copy = row.clone();
        compares = 0; swaps = 0; sortByFullPasses(row); long fullCompares = compares, fullSwaps = swaps;
        compares = 0; swaps = 0; int passes = sort(copy); long shortCompares = compares, shortSwaps = swaps;
        assert fullCompares == 24_990_001 && fullSwaps == 2_622 && shortCompares == 59_803 && shortSwaps == 2_622;
        assert passes == 13;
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
| Swap two boxes in place | swap-two-boxes | `SwapTwoBoxes.swap` |
| A sorted copy to check against | sort-the-row | `SortTheRow.sorted` |
| The untidy shelf | new | `BubbleSort.shelf` |
| First try: every pass along the whole row | new | `BubbleSort.sortByFullPasses` |
| Stop each pass at the last swap | new | `BubbleSort.sort` |
| Bubble the rows of a grid up | new | `BubbleSort.minSwaps` |
| Can sorting stretches turn one string into another? | new | `BubbleSort.isTransformable` |


## What it costs

In the worst case, a row in reverse order, the passes still compare about half the square of the length. A nearly sorted row finishes in a few passes, and the swaps always equal the pairs in the wrong order.


## Where it came from

Sorting by exchanging neighbours was described in early surveys of sorting methods; the name bubble sort is in Iverson's A Programming Language of 1962 [label: documented] [src: K. E. Iverson, A Programming Language, Wiley, 1962].


## Unlocked

- LC 1536 Minimum Swaps to Arrange a Binary Grid · anchor
- LC 1585 Check If String Is Transformable With Substring Sort Operations · constraint


## The hook

A code editor gets a file of 200,000 round brackets that do not match up. It may only add brackets, never take any away, and it wants to add as few as it can so every opener has its closer. How many must it add, and can one reading of the file tell?
