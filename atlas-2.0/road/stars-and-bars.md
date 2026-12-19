---
stop: stars-and-bars
title: Stars and bars
class: StarsAndBars
builds_on: ncr-with-pascal-s-triangle
ideas: I-A0766
borrows: ArrayList List
status: draft
date: 2026-12-16
---

## The scene

The depot is handing out 20 identical bonus vouchers among its 5 crews, and a crew may get none. The union wants the number of different ways the vouchers could be shared, to be sure the draw covers them all. Only how many each crew gets matters, since the vouchers are alike. The yard's planner can count small cases on paper, two crews and three vouchers give four shares, but next year's bonus is bigger, and next quarter there may be 1,000 vouchers to share among 6 crews. The planner wants a count that does not need the shares written out.


## In hand

From stop 215 (nCr with Pascal's triangle) the number of ways to choose r places out of n, built a row at a time, with one row kept, or as remainders when it grows too large. From stop 76 and stop 61 the habit of breaking a count into smaller counts of the same kind.


## First try

List the shares. Give the first crew 0, 1, 2 and so on up to all the vouchers, and for each choice share what is left among the remaining crews in the same way, until one crew takes the rest. Count the shares the list produces.


## The wall

The list is right, 10,626 shares for 20 vouchers in 12,650 steps, but it can never take fewer steps than there are shares. With 60 vouchers and 6 crews it already takes 8,936,928 steps, and with 1,000 vouchers there are 8,459,043,543,951 shares to walk through, one at a time.


## The turn

Lay the 20 vouchers in a row and put 4 dividers among them: the vouchers before the first divider go to crew one, those between the first and second to crew two, and so on. Every share is exactly one such row, and every row is a share. The row has 24 places, and a share is just a choice of which 4 hold dividers, so the count is 24 choose 4, which is 10,626. In general n items and k boxes give n plus k minus 1 choose k minus 1. If every crew must get one, hand one to each first and share the rest. The same picture counts the ways to split a prime's copies among the places of an array, and the climbs left over in a pair of monotone rows.


## The tool

```java
import java.util.ArrayList;
import java.util.List;

public class StarsAndBars {
    static long steps;
    static final int MOD = 1_000_000_007;

    // First try: list every share, crew by crew, and count the list.
    public static long countByListing(int vouchers, int crews) {
        steps = 0;
        return listFrom(vouchers, crews);
    }

    private static long listFrom(int left, int crews) {
        steps++;
        if (crews == 1) return 1;
        long total = 0;
        for (int give = 0; give <= left; give++) total += listFrom(left - give, crews - 1);
        return total;
    }

    // The turn: n vouchers and k-1 dividers fill n+k-1 places; choose where the dividers go.
    public static long shares(int vouchers, int crews) {
        if (crews <= 0) return vouchers == 0 ? 1 : 0;
        return NcrWithPascalSTriangle.choose(vouchers + crews - 1, crews - 1);
    }

    // Every crew gets at least one: hand one to each first, then share the rest freely.
    public static long sharesAtLeastOne(int vouchers, int crews) {
        if (vouchers < crews) return 0;
        return shares(vouchers - crews, crews);
    }

    // One row of Pascal's triangle kept as remainders, wide only up to r.
    public static int chooseMod(int n, int r) {
        if (r < 0 || r > n) return 0;
        r = Math.min(r, n - r);
        int[] row = new int[r + 1];
        row[0] = 1;
        for (int i = 1; i <= n; i++)
            for (int j = Math.min(i, r); j >= 1; j--) row[j] = (row[j] + row[j - 1]) % MOD;
        return row[r];
    }

    // Exponents of the primes in v, found by trying divisors up to its square root.
    public static List<Integer> exponents(int v) {
        List<Integer> out = new ArrayList<>();
        for (int p = 2; (long) p * p <= v; p++) {
            int e = 0;
            while (v % p == 0) { v /= p; e++; }
            if (e > 0) out.add(e);
        }
        if (v > 1) out.add(1);
        return out;
    }

    // Count Ways to Make Array With Product: share each prime's copies among the k places.
    public static int[] waysToFillArray(int[][] queries) {
        int[] ans = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int k = queries[q][0], n = queries[q][1];
            long ways = 1;
            for (int e : exponents(n)) ways = ways * chooseMod(e + k - 1, e) % MOD;
            ans[q] = (int) ways;
        }
        return ans;
    }

    // Count the Number of Ideal Arrays: the last value fixes the primes; each prime's
    // copies are shared among the n places where the array may grow.
    public static int idealArrays(int n, int maxValue) {
        int[][] table = new int[15][];
        long total = 0;
        for (int v = 1; v <= maxValue; v++) {
            long ways = 1;
            for (int e : exponents(v)) {
                if (table[e] == null) table[e] = new int[] {chooseMod(e + n - 1, e)};
                ways = ways * table[e][0] % MOD;
            }
            total = (total + ways) % MOD;
        }
        return (int) total;
    }

    // Find the Count of Monotonic Pairs II: the first row must climb at least where nums climbs;
    // what is left of nums' last value is shared among the start, the n-1 steps and the slack.
    public static int countOfPairs(int[] nums) {
        int n = nums.length;
        long need = 0;
        for (int i = 1; i < n; i++) need += Math.max(0, nums[i] - nums[i - 1]);
        long free = nums[n - 1] - need;
        if (free < 0) return 0;
        return chooseMod((int) free + n, n);
    }

    // ---- the checks (not part of the tool)
    static long pairsByBrute(int[] nums) {
        int n = nums.length;
        long[] ways = new long[nums[0] + 1];
        for (int a = 0; a <= nums[0]; a++) ways[a] = 1;
        for (int i = 1; i < n; i++) {
            long[] next = new long[nums[i] + 1];
            for (int a = 0; a <= nums[i]; a++)
                for (int b = 0; b <= Math.min(a, nums[i - 1]); b++)
                    if (nums[i] - a <= nums[i - 1] - b) next[a] += ways[b];
            ways = next;
        }
        long s = 0;
        for (long w : ways) s += w;
        return s;
    }

    static long idealByBrute(int n, int maxValue) {
        long[] end = new long[maxValue + 1];
        for (int v = 1; v <= maxValue; v++) end[v] = 1;
        for (int len = 2; len <= n; len++) {
            long[] next = new long[maxValue + 1];
            for (int v = 1; v <= maxValue; v++)
                for (int w = v; w <= maxValue; w += v) next[w] += end[v];
            end = next;
        }
        long s = 0;
        for (long x : end) s += x;
        return s;
    }

    public static void selfCheck() {
        for (int n = 0; n <= 9; n++)
            for (int k = 1; k <= 5; k++) {
                assert countByListing(n, k) == shares(n, k);
                assert chooseMod(n + k - 1, k - 1) == shares(n, k);
            }
        assert shares(20, 5) == 10626;
        assert sharesAtLeastOne(7, 3) == 15 && sharesAtLeastOne(2, 3) == 0;
        int[] w = waysToFillArray(new int[][] {{2, 6}, {5, 1}, {73, 660}});
        assert w[0] == 4 && w[1] == 1 && w[2] == 50734910;
        int[] v = waysToFillArray(new int[][] {{1, 1}, {2, 2}, {3, 3}, {4, 4}, {5, 5}});
        assert v[0] == 1 && v[1] == 2 && v[2] == 3 && v[3] == 10 && v[4] == 5;
        assert idealArrays(2, 5) == 10 && idealArrays(5, 3) == 11;
        for (int n = 1; n <= 5; n++)
            for (int m = 1; m <= 12; m++) assert idealArrays(n, m) == idealByBrute(n, m);
        assert countOfPairs(new int[] {2, 3, 2}) == 4;
        assert countOfPairs(new int[] {5, 5, 5, 5}) == 126;
        long seed = 7;
        for (int t = 0; t < 200; t++) {
            int n = 1 + (int) (t % 5);
            int[] nums = new int[n];
            for (int i = 0; i < n; i++) {
                seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
                nums[i] = (int) ((seed >>> 16) % 8);
            }
            assert countOfPairs(nums) == pairsByBrute(nums);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        long listed = countByListing(20, 5);
        System.out.printf("20 vouchers, 5 crews: %,d shares listed in %,d steps; dividers give %,d%n",
            listed, steps, shares(20, 5));
        countByListing(60, 6);
        System.out.printf("60 vouchers, 6 crews: the list takes %,d steps for %,d shares%n", steps, shares(60, 6));
        System.out.printf("1,000 vouchers, 6 crews: %,d shares, one row of 6 boxes%n", shares(1000, 6));
        System.out.printf("20 vouchers, 5 crews, one each at least: %,d%n", sharesAtLeastOne(20, 5));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| First try: listing every share | new | `StarsAndBars.countByListing` |
| Choosing the places of the dividers | ncr-with-pascal-s-triangle | `NcrWithPascalSTriangle.choose` |
| Shares with none left out | new | `StarsAndBars.sharesAtLeastOne` |
| One row of the triangle kept as remainders, cut to r boxes | new | `StarsAndBars.chooseMod` |
| Prime exponents by trial division | new | `StarsAndBars.exponents` |
| Count Ways to Make Array With Product | new | `StarsAndBars.waysToFillArray` |
| Count the Number of Ideal Arrays | new | `StarsAndBars.idealArrays` |
| Find the Count of Monotonic Pairs II | new | `StarsAndBars.countOfPairs` |


## What it costs

One row of Pascal's triangle up to the place of the dividers: about n times k additions and k plus 1 numbers of room, whatever the number of shares.


## Where it came from

The divider picture for sharing like items among boxes was made popular, with the name stars and bars, by William Feller's probability textbook [label: documented] [src: W. Feller, An Introduction to Probability Theory and Its Applications, vol. 1, Wiley, 1950].


## Unlocked

- LC 1735 Count Ways to Make Array With Product · anchor
- LC 2338 Count the Number of Ideal Arrays · combo
- LC 2927 Distribute Candies Among Children III · combo
- LC 3251 Find the Count of Monotonic Pairs II · combo


## The hook

The planner now wants the count for 100,000 vouchers among 1,000 crews, kept as a remainder after dividing by 1,000,000,007 as the payroll system requires. One row of the triangle with 1,000 boxes, rebuilt 100,000 times over, is 100 million additions, and the yard asks for thousands of such counts a day. The quick formula divides factorials, but remainders cannot simply be divided. Is there a number that undoes multiplying by 120 when only remainders are kept?
