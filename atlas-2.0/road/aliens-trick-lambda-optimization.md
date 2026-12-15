---
stop: aliens-trick-lambda-optimization
title: Aliens trick (lambda optimization)
class: AliensTrickLambdaOptimization
builds_on: tabulation monotone-predicate subsets-via-bitmask linked-list
ideas: I-A0547 I-A0553
borrows: Arrays HashSet Set
status: draft
date: 2026-12-15
---

## The scene

The contractor from the last stop calls back with a catch. Every sack rides on its own pallet, and the truck has room for 40 pallets at most, so the best load of grout must now use 40 sacks or fewer. Next month the same contractor wants a barge: 10,000 kilograms and up to 400 pallets. In the office, the clerk who trades grout on the side has the same trouble with a different face. The price moves every day, buying low and selling high pays, but the broker allows at most 2,000 round trips in a year of 100,000 price ticks. Both want the best answer under a cap on how many pieces it uses.


## In hand

From stop 61 (tabulation) a table of boxes filled in an order where each box reads only finished ones. From stop 260, just before this, the upward loop that lets a sack go on top of itself. From stop 49 (monotone predicate), halving on any question whose answers run no, no, then yes, yes and never switch back. From stop 212 (subsets via bitmask), the total of every subset of a small row, each built from a smaller one.


## First try

Give each box a second index, the number of pieces used so far. For the truck, box j, c holds the best load of at most j sacks in c kilograms; for the trader, the best profit with at most j trips. Each box reads the boxes with one piece fewer.


## The wall

The second index multiplies the work by the cap. The barge takes 48,004,800 boxes, twelve sizes times 10,001 capacities times 400 pallets. The trader's table takes 200,000,000 boxes, 100,000 days times 2,000 trips. Double the cap and the work doubles again, though the answer at 400 pallets hardly differs from the answer at 399.


## The turn

Drop the cap and charge a fee instead. Every pallet costs a fee, every purchase pays a fee, and the plain table with no count runs once per fee, keeping beside each best the number of pieces it used, the fewest among equal bests. A higher fee never asks for more pieces, so the counts read many, many, then few, few: halve on the fee for the smallest one whose best uses at most the cap, and add the fee back for each allowed piece. The barge now takes 1,200,000 boxes and the trader 1,300,000, with the same answers, 94,636 and 211,018. But the fee is honest only when each extra piece gains no more than the one before. Each extra trip does gain less, because the best trips are taken first. Sacks do not: on the 1,000 kilogram truck the fee gives the true best for 35 of 40 caps, and at 32 pallets it promises 9,156 where the truth is 9,143. The same stop teaches a second split, for counts that no table can hold. Forty one-off numbers whose subset should come nearest a goal of 123,456,789 have 2 to the 40 subsets, over a trillion. Cut the row in half, list the 1,048,576 subset totals of each half, sort one list, and for each total of the other half halve for its nearest partner.


## The tool

```java
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class AliensTrickLambdaOptimization {
    public static long work;                             // boxes filled, to count the work

    // The yard's sacks: sizes of 3 to 40 kilograms with seeded values.
    public static int[][] sacks(int n, long seed) {
        int[] w = new int[n], v = new int[n];
        for (int i = 0; i < n; i++) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            w[i] = 3 + (int) ((seed >>> 16) % 38);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            v[i] = 5 * w[i] + (int) ((seed >>> 16) % (5 * w[i] + 1));
        }
        return new int[][] {w, v};
    }

    // The grout price, day by day: a seeded walk that never drops below 1.
    public static int[] prices(int days, long seed) {
        int[] p = new int[days];
        long x = seed, cur = 500;
        for (int d = 0; d < days; d++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            cur += (int) ((x >>> 33) % 41) - 20;
            if (cur < 1) cur = 1;
            p[d] = (int) cur;
        }
        return p;
    }

    // First try: a second index for the count. box[j][c] is the best load of at most j sacks in c kilograms.
    public static int palletsByTable(int[] w, int[] v, int cap, int k) {
        int[][] box = new int[k + 1][cap + 1];
        for (int j = 1; j <= k; j++)
            for (int c = 0; c <= cap; c++) {
                box[j][c] = box[j - 1][c];
                for (int i = 0; i < w.length; i++) {
                    work++;
                    if (w[i] <= c) box[j][c] = Math.max(box[j][c], box[j - 1][c - w[i]] + v[i]);
                }
            }
        return box[k][cap];
    }

    // One fee for every sack: the unbounded knapsack on value minus fee, the fewest sacks among equal bests.
    // Returns the best value after fees and the number of sacks it used.
    public static long[] withFee(int[] w, int[] v, int cap, long fee) {
        long[] val = new long[cap + 1];
        long[] cnt = new long[cap + 1];
        for (int c = 1; c <= cap; c++) {
            val[c] = val[c - 1]; cnt[c] = cnt[c - 1];
            for (int i = 0; i < w.length; i++) {
                work++;
                if (w[i] > c) continue;
                long nv = val[c - w[i]] + v[i] - fee, nc = cnt[c - w[i]] + 1;
                if (nv > val[c] || (nv == val[c] && nc < cnt[c])) { val[c] = nv; cnt[c] = nc; }
            }
        }
        return new long[] {val[cap], cnt[cap]};
    }

    // The turn: halve on the fee. A higher fee never asks for more sacks, so the counts read
    // many, many, ..., few, few: the smallest fee whose best uses k or fewer gives value plus fee times k.
    public static long palletsByFee(int[] w, int[] v, int cap, int k) {
        long lo = 0, hi = 0;
        for (int x : v) hi = Math.max(hi, x + 1L);
        while (lo < hi) {
            long mid = (lo + hi) / 2;
            if (withFee(w, v, cap, mid)[1] <= k) hi = mid; else lo = mid + 1;
        }
        return withFee(w, v, cap, lo)[0] + lo * k;
    }

    // Grout bought and sold again, at most k round trips: the table with a second index.
    public static long tradesByTable(int[] p, int k) {
        long[] free = new long[k + 1], hold = new long[k + 1];
        Arrays.fill(hold, Long.MIN_VALUE / 4);
        for (int x : p)
            for (int j = k; j >= 1; j--) {
                work++;
                free[j] = Math.max(free[j], hold[j] + x);
                hold[j] = Math.max(hold[j], free[j - 1] - x);
            }
        return free[k];
    }

    // The same with a fee on each purchase and no limit: two numbers per day, the fewest trips among equal bests.
    public static long[] tradesWithFee(int[] p, long fee) {
        long fv = 0, fc = 0, hv = Long.MIN_VALUE / 4, hc = 0;
        for (int x : p) {
            work++;
            long sv = hv + x, sc = hc;
            long bv = fv - x - fee, bc = fc + 1;
            if (sv > fv || (sv == fv && sc < fc)) { fv = sv; fc = sc; }
            if (bv > hv || (bv == hv && bc < hc)) { hv = bv; hc = bc; }
        }
        return new long[] {fv, fc};
    }

    public static long tradesByFee(int[] p, int k) {
        long lo = 0, hi = 1;
        for (int x : p) hi = Math.max(hi, x + 1L);
        while (lo < hi) {
            long mid = (lo + hi) / 2;
            if (tradesWithFee(p, mid)[1] <= k) hi = mid; else lo = mid + 1;
        }
        return tradesWithFee(p, lo)[0] + lo * k;
    }

    // Meet in the middle, first try: every subset of all n numbers.
    public static int closestByAllSubsets(int[] nums, int goal) {
        int best = Integer.MAX_VALUE;
        for (int t : SubsetsViaBitmask.totalsOfEverySet(nums)) best = Math.min(best, Math.abs(t - goal));
        return best;
    }

    // Closest Subsequence Sum: the totals of each half, one half sorted, and for each total of the other
    // half a halving search for the partner nearest goal minus that total.
    public static int minAbsDifference(int[] nums, int goal) {
        int h = nums.length / 2;
        int[] a = SubsetsViaBitmask.totalsOfEverySet(Arrays.copyOfRange(nums, 0, h));
        int[] b = SubsetsViaBitmask.totalsOfEverySet(Arrays.copyOfRange(nums, h, nums.length));
        Arrays.sort(b);
        int best = Integer.MAX_VALUE;
        for (int x : a) {
            long want = (long) goal - x;
            int i = MonotonePredicate.lowerBound(b, want);
            if (i < b.length) best = (int) Math.min(best, Math.abs((long) x + b[i] - goal));
            if (i > 0) best = (int) Math.min(best, Math.abs((long) x + b[i - 1] - goal));
        }
        return best;
    }

    // Partition Array Into Two Arrays to Minimize Sum Difference: the totals of each half, grouped by how
    // many numbers they take; k from the left half meets n - k from the right.
    public static int minimumDifference(int[] nums) {
        int n = nums.length / 2;
        long total = 0;
        for (int x : nums) total += x;
        int[] a = SubsetsViaBitmask.totalsOfEverySet(Arrays.copyOfRange(nums, 0, n));
        int[] b = SubsetsViaBitmask.totalsOfEverySet(Arrays.copyOfRange(nums, n, 2 * n));
        int[][] byCount = new int[n + 1][];
        int[] fill = new int[n + 1];
        for (int s = 0; s < b.length; s++) fill[Integer.bitCount(s)]++;
        for (int k = 0; k <= n; k++) byCount[k] = new int[fill[k]];
        Arrays.fill(fill, 0);
        for (int s = 0; s < b.length; s++) { int k = Integer.bitCount(s); byCount[k][fill[k]++] = b[s]; }
        for (int[] row : byCount) Arrays.sort(row);
        long best = Long.MAX_VALUE;
        for (int s = 0; s < a.length; s++) {
            int[] row = byCount[n - Integer.bitCount(s)];
            long want = total / 2 - a[s];
            int i = MonotonePredicate.lowerBound(row, want);
            for (int j = Math.max(0, i - 1); j <= Math.min(row.length - 1, i); j++)
                best = Math.min(best, Math.abs(total - 2L * (a[s] + row[j])));
        }
        return (int) best;
    }

    // Split Array With Same Average: shift each number to n times itself minus the total, then look for a
    // nonempty set that is not everything and sums to 0, one half's totals kept in a set.
    public static boolean splitArraySameAverage(int[] nums) {
        int n = nums.length;
        if (n < 2) return false;
        int total = 0;
        for (int x : nums) total += x;
        int[] s = new int[n];
        for (int i = 0; i < n; i++) s[i] = nums[i] * n - total;
        int h = n / 2;
        int[] a = SubsetsViaBitmask.totalsOfEverySet(Arrays.copyOfRange(s, 0, h));
        int[] b = SubsetsViaBitmask.totalsOfEverySet(Arrays.copyOfRange(s, h, n));
        Set<Integer> left = new HashSet<>();
        for (int m = 1; m < a.length; m++) { if (a[m] == 0) return true; left.add(a[m]); }
        for (int m = 1; m < b.length - 1; m++) if (b[m] == 0 || left.contains(-b[m])) return true;
        return false;
    }

    // ---- the checks (not part of the tool)
    static boolean averageBySubsets(int[] nums) {
        int n = nums.length, total = 0;
        for (int x : nums) total += x;
        int[] t = SubsetsViaBitmask.totalsOfEverySet(nums);
        for (int m = 1; m < (1 << n) - 1; m++) if ((long) t[m] * n == (long) total * Integer.bitCount(m)) return true;
        return false;
    }

    public static void selfCheck() {
        assert minAbsDifference(new int[] {5, -7, 3, 5}, 6) == 0;
        assert minAbsDifference(new int[] {7, -9, 15, -2}, -5) == 1;
        assert minAbsDifference(new int[] {1, 2, 3}, -7) == 7;
        assert minimumDifference(new int[] {3, 9, 7, 3}) == 2;
        assert minimumDifference(new int[] {-36, 36}) == 72;
        assert minimumDifference(new int[] {2, -1, 0, 4, -2, -9}) == 0;
        assert splitArraySameAverage(new int[] {1, 2, 3, 4, 5, 6, 7, 8});
        assert !splitArraySameAverage(new int[] {3, 1});
        long seed = 7;
        for (int t = 0; t < 200; t++) {
            int n = 2 + t % 12;
            int[] x = new int[n];
            for (int i = 0; i < n; i++) { seed = (seed * 1103515245L + 12345L) & 0x7fffffffL; x[i] = (int) ((seed >>> 16) % 21) - 10; }
            int g = (int) (seed % 41) - 20;
            assert minAbsDifference(x, g) == closestByAllSubsets(x, g);
            int[] y = new int[n];
            for (int i = 0; i < n; i++) y[i] = Math.abs(x[i]);
            assert splitArraySameAverage(y) == averageBySubsets(y);
        }
        for (long sd = 1; sd <= 20; sd++) {
            int[] p = prices(300, sd);
            for (int k = 1; k <= 12; k++) assert tradesByFee(p, k) == tradesByTable(p, k);
        }
    }

    public static void main(String[] args) {
        selfCheck();
        int[][] s = sacks(12, 261);
        int exact = 0;
        for (int k = 1; k <= 40; k++) if (palletsByTable(s[0], s[1], 1000, k) == palletsByFee(s[0], s[1], 1000, k)) exact++;
        System.out.println("pallets, 1000 kg: the fee gives the true best for " + exact + " of 40 limits");
        work = 0; int t = palletsByTable(s[0], s[1], 10_000, 400); long wt = work;
        work = 0; long f = palletsByFee(s[0], s[1], 10_000, 400);
        System.out.println("400 pallets, 10000 kg: table " + t + " after " + wt + " boxes, fee " + f + " after " + work);
        int[] p = prices(100_000, 261);
        work = 0; long a = tradesByTable(p, 2000); long wa = work;
        work = 0; long b = tradesByFee(p, 2000);
        System.out.println("2000 trips in 100000 days: table " + a + " after " + wa + " boxes, fee " + b + " after " + work);
        int[] x = new int[40];
        long sd = 261;
        for (int i = 0; i < 40; i++) { sd = sd * 6364136223846793005L + 1442695040888963407L; x[i] = (int) ((sd >>> 33) % 20_000_001) - 10_000_000; }
        System.out.println("40 numbers, goal 123456789: closest miss " + minAbsDifference(x, 123_456_789));
        System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| Seeded sack sizes and values | new | `AliensTrickLambdaOptimization.sacks` |
| Seeded grout prices | new | `AliensTrickLambdaOptimization.prices` |
| First try: a second index for the pallets | new | `AliensTrickLambdaOptimization.palletsByTable` |
| One fee per sack, fewest sacks among equal bests | new | `AliensTrickLambdaOptimization.withFee` |
| Halving on the fee for the pallets | new | `AliensTrickLambdaOptimization.palletsByFee` |
| First try: a second index for the trips | new | `AliensTrickLambdaOptimization.tradesByTable` |
| One fee per purchase | new | `AliensTrickLambdaOptimization.tradesWithFee` |
| Halving on the fee for the trips | new | `AliensTrickLambdaOptimization.tradesByFee` |
| Totals of every subset of a half | subsets-via-bitmask | `SubsetsViaBitmask.totalsOfEverySet` |
| Nearest partner in a sorted list | monotone-predicate | `MonotonePredicate.lowerBound` |
| First try: every subset of the whole row | new | `AliensTrickLambdaOptimization.closestByAllSubsets` |
| Closest Subsequence Sum | new | `AliensTrickLambdaOptimization.minAbsDifference` |
| Partition Array Into Two Arrays to Minimize Sum Difference | new | `AliensTrickLambdaOptimization.minimumDifference` |
| Split Array With Same Average | new | `AliensTrickLambdaOptimization.splitArraySameAverage` |


## What it costs

The fee costs one plain table per fee tried, and the halving tries about the logarithm of the largest value: 13 runs of the plain table for the trader, 10 for the barge. The split costs two lists of 2 to the n over 2 totals and a sort, about two million totals for forty numbers instead of a trillion subsets.


## Where it came from

Charging a price per unit of a limited resource and solving without the limit is Lagrangian relaxation [label: documented] [src: H. Everett, Generalized Lagrange multiplier method for solving problems of optimum allocation of resources, Operations Research 11, 1963]. Its name in contest circles comes from the task Aliens at the International Olympiad in Informatics [label: documented] [src: IOI 2016, Kazan, task Aliens]. Splitting a subset search into two halves is due to Horowitz and Sahni [label: documented] [src: E. Horowitz and S. Sahni, Computing partitions with applications to the knapsack problem, Journal of the ACM 21, 1974].


## Unlocked

- LC 1755 Closest Subsequence Sum · anchor
- LC 2035 Partition Array Into Two Arrays to Minimize Sum Difference · constraint
- LC 805 Split Array With Same Average · combo
- LC 3826 Minimum Partition Score · structure
- LC 3929 Minimum Partition Score II · constraint
- LC 3956 Maximum Sum of M Non-Overlapping Subarrays I · structure
- LC 3957 Maximum Sum of M Non-Overlapping Subarrays II · constraint
- LC 3850 Count Sequences to K · combo


## The hook

The barge is loaded, and now the pallets in the yard itself are a mess. There are 5,000 of them, numbered 0 to 4,999, standing in 5,000 numbered bays, each pallet in some wrong bay. The forklift can swap two pallets, and each swap is a slow trip. Sorting them the usual way moves pallets many times over. If every pallet were driven straight to its own bay, swapping out whichever pallet was standing there, how many trips would it take, and can any order do it in fewer?
