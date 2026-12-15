---
stop: unbounded-knapsack
title: Unbounded knapsack
class: UnboundedKnapsack
builds_on: 0-1-knapsack
ideas: I-A0409 I-A0402 I-A0414
borrows: Arrays HashMap List Map
status: draft
date: 2026-12-15
---

## The scene

The yard sells grout by the sack, and the sacks come in a dozen sizes, from 3 kilograms to 54, each with its own resale value on the price sheet. A contractor sends a truck that carries at most 1,000 kilograms and says to fill it with whatever sacks are worth the most, any sizes, as many of each as the yard likes, since the stacks behind the shed never run out. The clerk reaches for the van program from stop 230, which picked the best prizes for a van of fixed size, and types in the twelve sizes. The answer is a load worth 3,807, which looks thin for a truck that size, and the foreman says the real best is far higher.


## In hand

From stop 230 (0-1 knapsack) a row of boxes, one for each capacity, where box c holds the best value that fits in c, and the loop that runs the capacities downwards for each item so that the item is counted at most once. From stop 61 (tabulation) the habit of filling boxes in an order where every box a box reads is already final.


## First try

The van program takes each size once, which is why 3,807 is thin. So list every size as many times as it could ever fit, 333 copies of the 3 kilogram sack and so on, and give the long list to the van program, which then may take any number of copies.


## The wall

The answer is right, 11,322, but the list of copies has 774 entries for twelve sizes, and the van program fills 762,958 boxes to get there. Small sacks swell the list most: each size of w kilograms costs a thousand divided by w entries, and each entry walks the whole row of capacities. The copies are all the same sack, yet the program weighs each one as a separate decision.


## The turn

Keep one entry per size and turn the loop round: run the capacities upwards, from the sack's own weight to 1,000. Box c then reads box c minus w, which this same pass has already filled and which may already hold this very sack. Adding the sack on top of a load that has it is exactly what an unlimited supply allows. At stop 230 the loop ran downwards for the opposite reason, so that box c minus w still held the old row, without the item. The direction of one loop is the whole difference between at most once and as many as you like. The truck now costs 11,608 boxes and comes to 11,322, the same as the long list. Two cousins follow from the same row. Rod cutting is this loop with lengths for weights: the best for each length is the best first piece plus the best for what is left. And when items come in groups, at most one choice from each, like taking the top few coins of one pile, the loop runs downwards again but tries every choice of the group in each box.


## The tool

```java
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UnboundedKnapsack {
    public static long work;                             // boxes updated, to count the work
    static final long MOD = 1_000_000_007L;

    // The yard's grout sacks: n sizes of 3 to 60 kilograms, each with a seeded value.
    public static int[][] sacks(int n, long seed) {
        int[] w = new int[n], v = new int[n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            w[i] = 3 + (int) ((seed >>> 16) % 58);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            v[i] = w[i] * 10 + (int) ((seed >>> 16) % (4 * w[i] + 1)) - 2 * w[i];
        }
        return new int[][] {w, v};
    }

    // First try: the 0/1 van of stop 230, each sack size listed once. It takes each size at most once.
    public static int onceEach(int[] w, int[] v, int cap) {
        return Stop01Knapsack.best(w, v, cap);
    }

    // Second try: list each size as many times as could ever fit, then run the 0/1 van on the long list.
    public static int byCopies(int[] w, int[] v, int cap) {
        int total = 0;
        for (int x : w) total += cap / x;
        int[] ww = new int[total], vv = new int[total];
        int k = 0;
        for (int i = 0; i < w.length; i++)
            for (int t = 0; t < cap / w[i]; t++) { ww[k] = w[i]; vv[k++] = v[i]; }
        Stop01Knapsack.work = 0;
        int best = Stop01Knapsack.best(ww, vv, cap);
        work += Stop01Knapsack.work;
        return best;
    }

    // The turn: run the capacities upwards. Box [c] may already hold this sack when box [c + w] reads it,
    // so a sack can be added again on top of itself, as many times as it fits.
    public static int best(int[] w, int[] v, int cap) {
        int[] box = new int[cap + 1];
        for (int i = 0; i < w.length; i++)
            for (int c = w[i]; c <= cap; c++) {
                work++;
                box[c] = Math.max(box[c], box[c - w[i]] + v[i]);
            }
        return box[cap];
    }

    // Form Largest Integer With Digits That Add up to Target: most digits first, upward boxes; then from
    // the left take the largest digit that still leaves a full-length answer.
    public static String largestNumber(int[] cost, int target) {
        int[] most = new int[target + 1];
        java.util.Arrays.fill(most, Integer.MIN_VALUE);
        most[0] = 0;
        for (int d = 0; d < 9; d++)
            for (int c = cost[d]; c <= target; c++)
                if (most[c - cost[d]] != Integer.MIN_VALUE) most[c] = Math.max(most[c], most[c - cost[d]] + 1);
        if (most[target] < 0) return "0";
        StringBuilder sb = new StringBuilder();
        int left = target;
        while (left > 0)
            for (int d = 8; d >= 0; d--)
                if (cost[d] <= left && most[left - cost[d]] == most[left] - 1) { sb.append(d + 1); left -= cost[d]; break; }
        return sb.toString();
    }

    // Number of Ways to Earn Points: each type has a limited count; for each type, each total takes the
    // ways that use 0 .. count of that type.
    public static int waysToReachTarget(int target, int[][] types) {
        long[] ways = new long[target + 1];
        ways[0] = 1;
        for (int[] t : types)
            for (int s = target; s >= 1; s--)
                for (int k = 1; k <= t[0] && k * t[1] <= s; k++) ways[s] = (ways[s] + ways[s - k * t[1]]) % MOD;
        return (int) ways[target];
    }

    // Maximum Value of K Coins From Piles: each pile is a group; from a pile take its top j coins for some j.
    public static int maxValueOfCoins(List<List<Integer>> piles, int k) {
        int[] box = new int[k + 1];
        for (List<Integer> pile : piles)
            for (int c = k; c >= 1; c--) {
                int top = 0;
                for (int j = 1; j <= Math.min(c, pile.size()); j++) {
                    top += pile.get(j - 1);
                    box[c] = Math.max(box[c], box[c - j] + top);
                }
            }
        return box[k];
    }

    // Selling Pieces of Wood: a piece is sold whole if it has a price, or cut across into two pieces, each
    // of which may be cut again, any number of times: boxes over every height and width, small to large.
    public static long sellingWood(int m, int n, int[][] prices) {
        long[][] box = new long[m + 1][n + 1];
        for (int[] p : prices) box[p[0]][p[1]] = Math.max(box[p[0]][p[1]], p[2]);
        for (int h = 1; h <= m; h++)
            for (int w = 1; w <= n; w++) {
                for (int a = 1; a <= h / 2; a++) box[h][w] = Math.max(box[h][w], box[a][w] + box[h - a][w]);
                for (int b = 1; b <= w / 2; b++) box[h][w] = Math.max(box[h][w], box[h][b] + box[h][w - b]);
            }
        return box[m][n];
    }

    // Minimum Time to Finish the Race: the cheapest run of k laps on one fresh tyre, for small k; then laps
    // are filled with such runs any number of times, a change between runs.
    public static int minimumFinishTime(int[][] tires, int changeTime, int numLaps) {
        long[] run = new long[numLaps + 1];
        java.util.Arrays.fill(run, Long.MAX_VALUE);
        for (int[] t : tires) {
            long lap = t[0], sum = 0;
            for (int k = 1; k <= numLaps && lap < (long) t[0] + changeTime; k++) {
                sum += lap;
                run[k] = Math.min(run[k], sum);
                lap *= t[1];
            }
        }
        long[] box = new long[numLaps + 1];
        java.util.Arrays.fill(box, Long.MAX_VALUE);
        box[0] = -changeTime;
        for (int i = 1; i <= numLaps; i++)
            for (int k = 1; k <= i; k++)
                if (run[k] != Long.MAX_VALUE && box[i - k] != Long.MAX_VALUE) box[i] = Math.min(box[i], box[i - k] + changeTime + run[k]);
        return (int) box[numLaps];
    }

    // Count of Sub-Multisets With Bounded Sum: each value v may be used up to its count c. Along each
    // remainder of v, the ways for a sum are a sliding window of c + 1 earlier boxes; zeros only multiply.
    public static int countSubMultisets(List<Integer> nums, int l, int r) {
        Map<Integer, Integer> count = new HashMap<>();
        for (int x : nums) count.merge(x, 1, Integer::sum);
        long[] ways = new long[r + 1];
        ways[0] = 1;
        for (Map.Entry<Integer, Integer> e : count.entrySet()) {
            int v = e.getKey(), c = e.getValue();
            if (v == 0) continue;
            long[] next = new long[r + 1];
            for (int s = 0; s <= r; s++) {
                next[s] = ways[s] + (s >= v ? next[s - v] : 0);
                if (s >= (long) (c + 1) * v) next[s] -= ways[s - (c + 1) * v];
                next[s] = ((next[s] % MOD) + MOD) % MOD;
            }
            ways = next;
        }
        long total = 0;
        for (int s = l; s <= r; s++) total = (total + ways[s]) % MOD;
        return (int) (total * (count.getOrDefault(0, 0) + 1) % MOD);
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        assert largestNumber(new int[] {4, 3, 2, 5, 6, 7, 2, 5, 5}, 9).equals("7772");
        assert largestNumber(new int[] {7, 6, 5, 5, 5, 6, 8, 7, 8}, 12).equals("85");
        assert largestNumber(new int[] {2, 4, 6, 2, 4, 6, 4, 4, 4}, 5).equals("0");
        assert waysToReachTarget(6, new int[][] {{6, 1}, {3, 2}, {2, 3}}) == 7;
        assert waysToReachTarget(5, new int[][] {{50, 1}, {50, 2}, {50, 5}}) == 4;
        assert waysToReachTarget(18, new int[][] {{6, 1}, {3, 2}, {2, 3}}) == 1;
        assert maxValueOfCoins(List.of(List.of(1, 100, 3), List.of(7, 8, 9)), 2) == 101;
        assert maxValueOfCoins(List.of(List.of(100), List.of(100), List.of(100), List.of(100), List.of(100), List.of(100),
            List.of(1, 1, 1, 1, 1, 1, 700)), 7) == 706;
        assert sellingWood(3, 5, new int[][] {{1, 4, 2}, {2, 2, 7}, {2, 1, 3}}) == 19;
        assert sellingWood(4, 6, new int[][] {{3, 2, 10}, {1, 4, 2}, {4, 1, 3}}) == 32;
        assert minimumFinishTime(new int[][] {{2, 3}, {3, 4}}, 5, 4) == 21;
        assert minimumFinishTime(new int[][] {{1, 10}, {2, 2}, {3, 4}}, 6, 5) == 25;
        assert countSubMultisets(List.of(1, 2, 2, 3), 6, 6) == 1;
        assert countSubMultisets(List.of(2, 1, 4, 2, 7), 1, 5) == 7;
        assert countSubMultisets(List.of(1, 2, 1, 3, 5, 2), 3, 5) == 9;
        for (long seed = 1; seed <= 30; seed++) {
            int[][] s = sacks(4, seed);
            int cap = 50 + (int) (seed * 7 % 150);
            assert best(s[0], s[1], cap) == byCopies(s[0], s[1], cap);
            assert best(s[0], s[1], cap) >= onceEach(s[0], s[1], cap);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] s = sacks(12, 260);
        int cap = 1000;
        System.out.println("12 sizes, 1000 kg: each size once gives " + onceEach(s[0], s[1], cap));
        work = 0; int a = byCopies(s[0], s[1], cap); long wa = work;
        work = 0; int b = best(s[0], s[1], cap);
        System.out.println("copies of every size give " + a + " after " + wa + " boxes; the upward loop " + b + " after " + work);
        int[][] big = sacks(50, 261);
        work = 0; long t0 = System.nanoTime(); int c = best(big[0], big[1], 100_000);
        System.out.println("50 sizes, 100000 kg: " + c + " after " + work + " boxes, " + (System.nanoTime() - t0) / 1_000_000 + " ms");
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded sack sizes and values | new | `UnboundedKnapsack.sacks` |
| First try: the van program, each size once | 0-1-knapsack | `Stop01Knapsack.best` |
| Second try: copies of every size given to the van program | new | `UnboundedKnapsack.byCopies` |
| The upward loop, any number of each size | new | `UnboundedKnapsack.best` |
| Form Largest Integer With Digits That Add up to Target | new | `UnboundedKnapsack.largestNumber` |
| Number of Ways to Earn Points, each count capped | new | `UnboundedKnapsack.waysToReachTarget` |
| Maximum Value of K Coins From Piles, one group per pile | new | `UnboundedKnapsack.maxValueOfCoins` |
| Selling Pieces of Wood, cuts reused at every size | new | `UnboundedKnapsack.sellingWood` |
| Minimum Time to Finish the Race, runs reused | new | `UnboundedKnapsack.minimumFinishTime` |
| Count of Sub-Multisets With Bounded Sum, window over remainders | new | `UnboundedKnapsack.countSubMultisets` |


## What it costs

One pass per size over the row of capacities: sizes times capacity boxes, and one row of capacity plus one numbers. Fifty sizes and a 100,000 kilogram order take 4,998,328 boxes, a few milliseconds.


## Where it came from

The unbounded knapsack and its upward recurrence were studied as knapsack functions for the cutting-stock problem [label: documented] [src: P. C. Gilmore and R. E. Gomory, The theory and computation of knapsack functions, Operations Research 14, 1966]. That the loop direction alone separates the bounded from the unbounded version is classroom folklore [label: folklore].


## Unlocked

- LC 2218 Maximum Value of K Coins From Piles · anchor
- LC 2188 Minimum Time to Finish the Race · structure
- LC 2312 Selling Pieces of Wood · structure
- LC 2585 Number of Ways to Earn Points · structure
- LC 1449 Form Largest Integer With Digits That Add up to Target · constraint
- LC 2902 Count of Sub-Multisets With Bounded Sum · constraint
- LC 3610 Minimum Number of Primes to Sum to Target · combo


## The hook

The contractor calls back: every sack needs its own pallet, and the truck has room for 40 pallets at most. The boxes could carry a second index, the number of sacks so far, but that multiplies the work by 40, and at 400 pallets by 400. What if each sack instead paid a fee for its pallet, and the fee were raised until the best load used 40 sacks or fewer? How would the yard find that fee, and is the answer it gives the true best?
