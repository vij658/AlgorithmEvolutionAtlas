---
stop: relative-sort-order
title: Relative sort order
class: RelativeSortOrder
builds_on: counting-sort
ideas: I-A0116
borrows: Arrays
status: draft
date: 2026-12-16
---

## The scene

The night picker's list holds 200,000 picks, each a product code from 0 to 1,000. The picker walks the warehouse in a fixed order that passes 300 of the codes, aisle by aisle, and the list must follow that walking order so the picker never doubles back. Codes not on the walk are kept at the back of the warehouse and go at the end of the list, smallest code first. The list prints at ten in the evening, before the night shift clocks on.


## In hand

From stop 102 (counting sort) the trick of counting each value once in a table indexed by the value, then walking the table in order and writing each value as many times as it was counted.


## First try

For each of the 300 codes on the walking order, read the whole list and copy out the picks with that code. Then collect the picks whose codes are not on the walk and sort them by counting.


## The wall

Reading the whole list once for each code on the walk is 300 passes over 200,000 picks: 60,200,000 reads, with most of each pass finding nothing to copy. A longer walk through a bigger warehouse makes every night's list slower still.


## The turn

Counting sort already counts every code in one pass; it just writes the counts out in the order of the codes. So count once, then walk the walking order instead and write each code as many times as it was counted, setting its count to zero. Then walk the codes from 0 up and write whatever counts are left. The night's list takes 401,301 steps.


## The tool

```java
import java.util.Arrays;

public class RelativeSortOrder {
    public static long steps;                            // picks read or written, or boxes visited

    // The night's picks: n product codes from 0 to 1,000.
    public static int[] picks(int n, long seed) {
        int[] p = new int[n];
        long x = seed;
        for (int i = 0; i < n; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            p[i] = (int) ((x >>> 33) % 1_001);
        }
        return p;
    }

    // The walking order of the aisles: k different product codes, in the order the picker passes them.
    public static int[] walkingOrder(int k, long seed) {
        int[] all = new int[1_001];
        for (int i = 0; i < all.length; i++) all[i] = i;
        long x = seed;
        for (int i = 0; i < k; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            int j = i + (int) ((x >>> 33) % (all.length - i));
            int t = all[i]; all[i] = all[j]; all[j] = t;
        }
        return Arrays.copyOf(all, k);
    }

    // The first try: for each code on the walking order, one pass over all the picks to copy that code out;
    // then the codes not on the walk, sorted by counting.
    public static int[] sortByPasses(int[] picks, int[] order) {
        int[] out = new int[picks.length];
        boolean[] onWalk = new boolean[1_001];
        int w = 0;
        for (int code : order) {
            onWalk[code] = true;
            for (int p : picks) { steps++; if (p == code) out[w++] = p; }
        }
        int rest = 0;
        for (int p : picks) if (!onWalk[p]) rest++;
        int[] left = new int[rest];
        rest = 0;
        for (int p : picks) { steps++; if (!onWalk[p]) left[rest++] = p; }
        for (int p : CountingSort.sort(left, 0, 1_000)) out[w++] = p;
        return out;
    }

    // The turn: count every code once. Then walk the walking order and write each code as many times as it
    // was counted, setting its count to zero; then walk the codes from 0 up and write whatever is left.
    public static int[] sort(int[] picks, int[] order) {
        int[] count = new int[1_001];
        for (int p : picks) { steps++; count[p]++; }
        int[] out = new int[picks.length];
        int w = 0;
        for (int code : order) {
            steps++;
            while (count[code] > 0) { steps++; out[w++] = code; count[code]--; }
        }
        for (int code = 0; code <= 1_000; code++) {
            steps++;
            while (count[code] > 0) { steps++; out[w++] = code; count[code]--; }
        }
        return out;
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        // LC 1122.
        int[] a = {2, 3, 1, 3, 2, 4, 6, 7, 9, 2, 19}, b = {2, 1, 4, 3, 9, 6};
        int[] want = {2, 2, 2, 1, 4, 3, 3, 9, 6, 7, 19};
        assert Arrays.equals(sort(a, b), want) && Arrays.equals(sortByPasses(a, b), want);
        assert Arrays.equals(sort(new int[] {28, 6, 22, 8, 44, 17}, new int[] {22, 28, 8, 6}), new int[] {22, 28, 8, 6, 17, 44});
        assert Arrays.equals(sort(new int[] {5, 1, 5}, new int[0]), new int[] {1, 5, 5});
        for (long seed = 1; seed <= 20; seed++) {
            int[] p = picks(500, seed), o = walkingOrder((int) (seed * 37 % 300), seed);
            assert Arrays.equals(sort(p, o), sortByPasses(p, o));
        }
        int[] night = picks(200_000, 2026L), walk = walkingOrder(300, 2026L);
        steps = 0; int[] x = sortByPasses(night, walk); long slow = steps;
        steps = 0; int[] y = sort(night, walk); long fast = steps;
        assert Arrays.equals(x, y);
        assert slow == 60_200_000 && fast == 401_301;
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
| Sort by counting | counting-sort | `CountingSort.sort` |
| The night's picks | new | `RelativeSortOrder.picks` |
| The walking order | new | `RelativeSortOrder.walkingOrder` |
| First try: one pass per code | new | `RelativeSortOrder.sortByPasses` |
| Count once, write in walking order | new | `RelativeSortOrder.sort` |


## What it costs

One pass to count, one pass over the walking order, one over the 1,001 codes, and one write per pick, so time in step with the picks plus the codes, and one table of 1,001 counts.


## Where it came from

Writing counts out in a custom order rather than the natural one is a small variation on counting sort with no single source [label: folklore].


## Unlocked

- LC 1122 Relative Sort Array · anchor


## The hook

The freight rate card is a grid of 2,000 by 2,000 prices that rise along every row and down every column. A clerk wants to know whether one exact price appears anywhere on the card. Reading all four million prices would take all afternoon. Can the order in both directions cut the search down?
