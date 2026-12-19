---
stop: bitset-dp
title: Bitset DP
class: BitsetDp
builds_on: bits-as-flags tabulation 0-1-knapsack
ideas: I-A0549 I-A0420
borrows: Arrays
status: draft
date: 2026-12-15
---

## The scene

The prize office has 2,000 vouchers, each worth between 300 and 999 tokens, and winners are paid in vouchers only, never in change. Before the draw the office wants a list of every total from 0 to 100,000 that it could hand over exactly, so that no prize on the board is one it cannot pay. Next year there will be 20,000 vouchers and prizes up to a million tokens, and the list has to be ready by the morning of the draw.


## In hand

- **0/1 knapsack** (`Stop01Knapsack`): a row of boxes, one per total, filled from the top down for each item, says which totals some set of items adds up to.
- **Tabulation** (`Tabulation`): fill the boxes in an order where each needs only boxes already filled.
- **Bits as flags** (`BitsAsFlags`): a row of yes-or-no facts is a row of bits in a number.


## First try

Take the knapsack row of stop 230 as it is. Keep one yes-or-no box for each total, set the box for 0, and for each voucher walk the totals from the top down, marking a total when the total one voucher lower was already marked. On the 2,000 vouchers it fills 200,002,000 boxes in about a third of a second and finds 99,685 totals that can be paid. Every total above 590 can be paid.


## The wall

The boxes are the vouchers times the totals. Next year's 20,000 vouchers and a million tokens make 20,000,020,000 boxes, a hundred times this year's. Each of those boxes holds a single yes or no, yet each is read and written one at a time. The computer works on 64 bits at once in every step, and the first try uses one of them.


## The turn

Lay the row of boxes out as a row of bits: bit s says whether the total s can be paid, and 64 totals sit in each machine word. Adding a voucher of value x marks total s whenever total s minus x was marked, which is the same as copying the whole row x places up and merging the copy into the row. A copy moved up is a shift, and a merge is an or, and both work a word at a time. So one voucher costs one pass over 1,563 words instead of 100,001 boxes, and the answer is exactly the same row.


## The tool

```java
import java.util.Arrays;

public class BitsetDp {
    public static long work;                            // boxes filled, or 64-bit words handled

    // n voucher values from lo to hi, from a seed.
    public static int[] vouchers(int n, int lo, int hi, long seed) {
        int[] v = new int[n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            v[i] = lo + (int) (seed % (hi - lo + 1));
        }
        return v;
    }

    // First try, the knapsack row of stop 230: one yes-or-no box per total, filled from the top down for each voucher.
    public static boolean[] reachableByBoxes(int[] v, int limit) {
        boolean[] can = new boolean[limit + 1];
        can[0] = true;
        for (int x : v)
            for (int s = limit; s >= 0; s--) {
                work++;
                if (s >= x && can[s - x]) can[s] = true;
            }
        return can;
    }

    // ---- a row of bits kept in 64-bit words: bit i of the row is bit (i % 64) of word i / 64
    public static long[] row(int bits) {
        return new long[(bits + 63) / 64];
    }

    public static void set(long[] r, int i) {
        r[i >>> 6] |= 1L << (i & 63);
    }

    public static boolean has(long[] r, int i) {
        return i >= 0 && (i >>> 6) < r.length && (r[i >>> 6] >>> (i & 63) & 1L) != 0;
    }

    // The whole row moved up by `by` bits (down if `by` is negative); bits pushed off either end are lost.
    public static long[] shifted(long[] r, int by) {
        int n = r.length;
        long[] out = new long[n];
        int q = Math.abs(by) >>> 6, b = Math.abs(by) & 63;
        for (int i = 0; i < n; i++) {
            work++;
            if (by >= 0) {
                int from = i - q;
                if (from < 0) continue;
                out[i] = r[from] << b;
                if (b != 0 && from - 1 >= 0) out[i] |= r[from - 1] >>> (64 - b);
            } else {
                int from = i + q;
                if (from >= n) continue;
                out[i] = r[from] >>> b;
                if (b != 0 && from + 1 < n) out[i] |= r[from + 1] << (64 - b);
            }
        }
        return out;
    }

    public static void orInto(long[] into, long[] from) {
        for (int i = 0; i < into.length; i++) into[i] |= from[i];
    }

    // Clear every bit from `bits` upward.
    public static void keepBelow(long[] r, int bits) {
        for (int i = 0; i < r.length; i++) {
            int lo = i * 64;
            if (lo >= bits) r[i] = 0;
            else if (bits - lo < 64) r[i] &= (1L << (bits - lo)) - 1;
        }
    }

    public static int count(long[] r) {
        int c = 0;
        for (long w : r) c += Long.bitCount(w);
        return c;
    }

    public static int highest(long[] r) {
        for (int i = r.length - 1; i >= 0; i--)
            if (r[i] != 0) return i * 64 + 63 - Long.numberOfLeadingZeros(r[i]);
        return -1;
    }

    // The turn: the row of totals is one long row of bits. Adding a voucher of value x is
    // one shift of the whole row by x and one merge.
    public static long[] reachableByBits(int[] v, int limit) {
        long[] r = row(limit + 1);
        set(r, 0);
        for (int x : v) {
            orInto(r, shifted(r, x));
            keepBelow(r, limit + 1);
        }
        return r;
    }

    public static boolean canSplitEvenly(int[] nums) {
        int total = 0;
        for (int x : nums) total += x;
        if (total % 2 == 1) return false;
        return has(reachableByBits(nums, total / 2), total / 2);
    }

    // Minimize the Difference Between Target and Chosen Elements: one number from each row;
    // the reachable sums after each row are the merge of the old sums moved by each value in the row.
    public static int minimizeTheDifference(int[][] mat, int target) {
        int most = 0;
        for (int[] rowValues : mat) { int m = 0; for (int x : rowValues) m = Math.max(m, x); most += m; }
        long[] sums = row(most + 1);
        set(sums, 0);
        for (int[] rowValues : mat) {
            long[] next = row(most + 1);
            for (int x : rowValues) orInto(next, shifted(sums, x));
            sums = next;
        }
        int best = Integer.MAX_VALUE;
        for (int s = 0; s <= most; s++) if (has(sums, s)) best = Math.min(best, Math.abs(s - target));
        return best;
    }

    // Check if There Is a Valid Parentheses String Path: for each cell, the bits are the open-bracket
    // counts some path can arrive with; an opening bracket moves the row up by one, a closing one down by one.
    public static boolean hasValidPath(char[][] grid) {
        int m = grid.length, n = grid[0].length, len = m + n - 1;
        if (len % 2 == 1 || grid[0][0] == ')' || grid[m - 1][n - 1] == '(') return false;
        long[][] at = new long[n][];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++) {
                long[] in = row(len + 2);
                if (i == 0 && j == 0) set(in, 0);
                if (i > 0) orInto(in, at[j]);
                if (j > 0) orInto(in, at[j - 1]);
                if (grid[i][j] == '(') at[j] = shifted(in, 1);
                else { in[0] &= ~1L; at[j] = shifted(in, -1); }     // a count of 0 cannot be closed
            }
        return has(at[n - 1], 0);
    }

    // Maximum Total Reward Using Operations: a value x can be added only while the total is below x.
    // Sort the values; for each, the totals below x are copied up by x and merged in.
    public static int maxTotalReward(int[] rewardValues) {
        int[] v = rewardValues.clone();
        Arrays.sort(v);
        int top = v[v.length - 1];
        long[] r = row(2 * top);
        set(r, 0);
        int last = -1;
        for (int x : v) {
            if (x == last) continue;
            last = x;
            long[] low = r.clone();
            keepBelow(low, x);
            orInto(r, shifted(low, x));
        }
        return highest(r);
    }

    // ---- the checks (not part of the tool)
    static int rewardByTrying(int[] v) {
        int best = 0;
        for (int mask = 0; mask < (1 << v.length); mask++) {
            int[] pick = new int[Integer.bitCount(mask)];
            for (int i = 0, k = 0; i < v.length; i++) if ((mask >> i & 1) == 1) pick[k++] = v[i];
            Arrays.sort(pick);
            int total = 0;
            boolean ok = true;
            for (int x : pick) { if (x <= total) { ok = false; break; } total += x; }
            if (ok) best = Math.max(best, total);
        }
        return best;
    }

    public static void selfCheck() {
        long[] r = row(200);
        set(r, 3); set(r, 70); set(r, 130);
        long[] up = shifted(r, 65), down = shifted(r, -65);
        assert has(up, 68) && has(up, 135) && has(up, 195) && count(up) == 3;
        assert has(down, 5) && has(down, 65) && count(down) == 2;
        keepBelow(r, 100);
        assert count(r) == 2 && highest(r) == 70;
        for (long seed = 1; seed <= 6; seed++) {
            int[] v = vouchers(25, 3, 60, seed);
            boolean[] a = reachableByBoxes(v, 400);
            long[] b = reachableByBits(v, 400);
            for (int s = 0; s <= 400; s++) {
                assert a[s] == has(b, s);
                if (s % 37 == 0) assert a[s] == Stop01Knapsack.subsetSum(v, s);
            }
            assert canSplitEvenly(v) == Stop01Knapsack.canPartition(v);
        }
        assert canSplitEvenly(new int[] {1, 5, 11, 5}) && !canSplitEvenly(new int[] {1, 2, 3, 5});
        assert minimizeTheDifference(new int[][] {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}, 13) == 0;
        assert minimizeTheDifference(new int[][] {{1}, {2}, {3}}, 100) == 94;
        assert minimizeTheDifference(new int[][] {{1, 2, 9, 8, 7}}, 6) == 1;
        assert hasValidPath(new char[][] {"(((".toCharArray(), ")()".toCharArray(), "(()".toCharArray(), "(()".toCharArray()});
        assert !hasValidPath(new char[][] {"))".toCharArray(), "((".toCharArray()});
        assert hasValidPath(new char[][] {"()".toCharArray()}) && !hasValidPath(new char[][] {")(".toCharArray()});
        assert maxTotalReward(new int[] {1, 1, 3, 3}) == 4;
        assert maxTotalReward(new int[] {1, 6, 4, 3, 2}) == 11;
        for (long seed = 1; seed <= 20; seed++) {
            int[] v = vouchers(12, 1, 40, seed);
            assert maxTotalReward(v) == rewardByTrying(v);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[] v = vouchers(2000, 300, 999, 234);
        work = 0; long t0 = System.nanoTime();
        boolean[] a = reachableByBoxes(v, 100000);
        long boxes = work, msA = (System.nanoTime() - t0) / 1_000_000;
        int canA = 0;
        for (boolean x : a) if (x) canA++;
        work = 0; t0 = System.nanoTime();
        long[] b = reachableByBits(v, 100000);
        long words = work, msB = (System.nanoTime() - t0) / 1_000_000;
        int lastGap = 100000;
        while (has(b, lastGap)) lastGap--;
        System.out.println("2000 vouchers, totals to 100000: boxes " + boxes + " (" + msA + " ms), " + canA
                + " totals can be paid; bits " + words + " words (" + msB + " ms), " + count(b) + " totals; last total that cannot be paid " + lastGap);
        int[] big = vouchers(20000, 300, 999, 2340);
        work = 0; t0 = System.nanoTime();
        long[] c = reachableByBits(big, 1000000);
        System.out.println("20000 vouchers, totals to 1000000: bits " + work + " words, " + (System.nanoTime() - t0) / 1_000_000
                + " ms, " + count(c) + " totals; boxes would be " + 20000L * 1000001L);
        int[] rewards = vouchers(50000, 1, 50000, 3181);
        work = 0; t0 = System.nanoTime();
        System.out.println("50000 rewards: best total " + maxTotalReward(rewards) + " after " + work + " words, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Voucher values from a seed | new | `BitsetDp.vouchers` |
| First try: one box per total | new | `BitsetDp.reachableByBoxes` |
| One total, box by box, to compare | 0-1-knapsack | `Stop01Knapsack.subsetSum` |
| An even split, box by box, to compare | 0-1-knapsack | `Stop01Knapsack.canPartition` |
| A row of bits in 64-bit words | new | `BitsetDp.row`, `BitsetDp.set`, `BitsetDp.has` |
| The whole row moved up or down | new | `BitsetDp.shifted` |
| Merge, cut off and count | new | `BitsetDp.orInto`, `BitsetDp.keepBelow`, `BitsetDp.count`, `BitsetDp.highest` |
| Every total, a word at a time | new | `BitsetDp.reachableByBits` |
| An even split, by bits | new | `BitsetDp.canSplitEvenly` |
| Minimize the Difference Between Target and Chosen Elements | new | `BitsetDp.minimizeTheDifference` |
| Check if There Is a Valid Parentheses String Path | new | `BitsetDp.hasValidPath` |
| Maximum Total Reward Using Operations | new | `BitsetDp.maxTotalReward` |


## What it costs

The work is the same table divided by 64: the vouchers times the totals over 64 words. This year's list takes 3,126,000 words in about 50 milliseconds against 200,002,000 boxes, with the same 99,685 totals. Next year's 20,000 vouchers and a million tokens take 312,520,000 words in about a second; the boxes would number 20,000,020,000. The trick only helps where each box is a plain yes or no. A row that keeps the best value for each total, as the van did, cannot be packed this way.


## Where it came from

Using the bits of machine words as a row of yes-or-no answers, so that one shift and one or update them all, was made widely known for text search by Ricardo Baeza-Yates and Gaston Gonnet [label: documented][src: Baeza-Yates and Gonnet, A new approach to text searching, Communications of the ACM 35(10), 1992]. Applying the same shift and or to the row of reachable sums is a standard technique in competitive programming with no single author [label: folklore].


## Unlocked

- LC 1981 Minimize the Difference Between Target and Chosen Elements · anchor
- LC 2267 Check if There Is a Valid Parentheses String Path · structure
- LC 3180 Maximum Total Reward Using Operations I · combo
- LC 3181 Maximum Total Reward Using Operations II · combo


## The hook

The prize van comes back with a second limit. It may carry 1,000 kilograms, and its floor has room for only 40 crates, and each prize has a weight and a number of crates. A box for each prize and each weight was enough when weight was the only thing that could run out. What does a half-packed van need to know now that two things can?
